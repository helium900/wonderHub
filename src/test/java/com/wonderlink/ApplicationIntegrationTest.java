package com.wonderlink;

import com.wonderlink.dto.*;
import com.wonderlink.entities.*;
import com.wonderlink.enums.*;
import com.wonderlink.exceptions.BusinessException;
import com.wonderlink.repositories.*;
import com.wonderlink.services.*;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationIntegrationTest {
    @Autowired UserService users;
    @Autowired TripService trips;
    @Autowired ProfileService profiles;
    @Autowired MembershipService memberships;
    @Autowired ItineraryService itineraries;
    @Autowired ExpenseService expenses;
    @Autowired TripMemberRepository memberRepository;
    @Autowired UserRepository userRepository;
    @Autowired JoinRequestRepository requestRepository;
    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
    @Autowired PasswordEncoder passwords;
    @Autowired MockMvc mvc;
    User owner;
    User traveller;
    Trip trip;

    @BeforeEach void setup() {
        owner = account("Owner"); traveller = account("Traveller"); trip = trips.create(owner, tripForm(4));
    }
    User account(String name) {
        RegistrationForm form = new RegistrationForm(); form.setName(name); form.setEmail(UUID.randomUUID() + "@example.com");
        form.setPassword("TestPass123!"); return users.register(form);
    }
    TripForm tripForm(int capacity) {
        TripForm form = new TripForm(); form.setDestination("Goa"); form.setDescription("A relaxed beach trip.");
        form.setStartDate(LocalDate.now().plusDays(10)); form.setEndDate(LocalDate.now().plusDays(14));
        form.setBudget(new BigDecimal("10000.00")); form.setMaxMembers(capacity); form.setTravelStyle(TravelStyle.BACKPACKING); form.setInterests("food, hiking"); return form;
    }
    JoinRequest request(User user) {
        memberships.requestToJoin(trip.getId(), user);
        return memberships.list(user.getId()).stream().filter(i -> i.getTrip().getId().equals(trip.getId())).findFirst().orElseThrow();
    }
    void join(User user) { JoinRequest invitation = request(user); memberships.respond(trip.getId(), invitation.getId(), owner.getId(), true); }
    ActivityForm activity(LocalDate date, int start, int end) {
        ActivityForm form = new ActivityForm(); form.setActivity("Walk"); form.setDescription("Explore together."); form.setDate(date);
        form.setStartTime(LocalTime.of(start, 0)); form.setEndTime(LocalTime.of(end, 0)); form.setEstimatedCost(new BigDecimal("100.00")); return form;
    }

    @Test void duplicateEmailIsRejectedIgnoringCaseAndPasswordIsHashed() {
        RegistrationForm form = new RegistrationForm(); form.setName("Duplicate"); form.setEmail(owner.getEmail().toUpperCase(Locale.ROOT)); form.setPassword("TestPass123!");
        assertThatThrownBy(() -> users.register(form)).isInstanceOf(BusinessException.class);
        assertThat(owner.getPassword()).startsWith("$2"); assertThat(passwords.matches("TestPass123!", owner.getPassword())).isTrue();
    }
    @Test void databaseUniqueConstraintRejectsDuplicateEmail() {
        User duplicate = new User(); duplicate.setName("Duplicate"); duplicate.setEmail(owner.getEmail()); duplicate.setPassword("irrelevant");
        assertThatThrownBy(() -> userRepository.saveAndFlush(duplicate)).isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test void creatorIsAutomaticallyAConfirmedMember() {
        assertThat(trips.isMember(trip.getId(), owner.getId())).isTrue(); assertThat(memberRepository.countByTripId(trip.getId())).isEqualTo(1);
    }
    @Test void duplicateJoiningRequestsAreRejected() {
        request(traveller);
        assertThatThrownBy(() -> memberships.requestToJoin(trip.getId(), traveller)).isInstanceOf(BusinessException.class);
    }
    @Test void approvalAssignsTripRoles() {
        JoinRequest request = request(traveller);
        memberships.respond(trip.getId(), request.getId(), owner.getId(), true);
        assertThat(trips.members(trip.getId())).extracting(TripMember::getRole)
                .containsExactly(TripMemberRole.ORGANIZER, TripMemberRole.MEMBER);
        assertThat(requestRepository.findById(request.getId()).orElseThrow().getStatus()).isEqualTo(RequestStatus.ACCEPTED);
        assertThatThrownBy(() -> memberships.respond(trip.getId(), request.getId(), owner.getId(), true))
                .isInstanceOf(BusinessException.class);
    }
    @Test void rejectingDoesNotAddMemberAndRequestMayBeRetried() {
        JoinRequest invitation = request(traveller); memberships.respond(trip.getId(), invitation.getId(), owner.getId(), false);
        assertThat(trips.isMember(trip.getId(), traveller.getId())).isFalse();
        assertThat(request(traveller).getStatus()).isEqualTo(RequestStatus.PENDING);
    }
    @Test void onlyOrganiserCanAnswer() {
        JoinRequest invitation = request(traveller);
        assertThatThrownBy(() -> memberships.respond(trip.getId(), invitation.getId(), traveller.getId(), true)).isInstanceOf(AccessDeniedException.class);
    }
    @Test void fullTripRejectsJoiningRequests() {
        trips.update(trip.getId(), owner.getId(), tripForm(1));
        assertThatThrownBy(() -> request(traveller)).isInstanceOf(BusinessException.class).hasMessageContaining("full");
    }
    @Test void simultaneousApprovalsCannotExceedCapacity() throws Exception {
        trips.update(trip.getId(), owner.getId(), tripForm(2));
        User other = account("Other"); JoinRequest first = request(traveller); JoinRequest second = request(other);
        CountDownLatch ready = new CountDownLatch(2); CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (JoinRequest invitation : List.of(first, second)) {
                results.add(pool.submit(() -> {
                    ready.countDown(); if (!go.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Start timed out");
                    try { memberships.respond(trip.getId(), invitation.getId(), owner.getId(), true); return true; }
                    catch (BusinessException exception) { assertThat(exception).hasMessageContaining("full"); return false; }
                }));
            }
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue(); go.countDown();
            int accepted = 0; for (Future<Boolean> result : results) if (result.get(15, TimeUnit.SECONDS)) accepted++;
            assertThat(accepted).isEqualTo(1); assertThat(memberRepository.countByTripId(trip.getId())).isEqualTo(2);
        } finally { go.countDown(); pool.shutdownNow(); }
    }
    @Test void duplicateMembershipIsAlsoPreventedByDatabase() {
        TripMember duplicate = new TripMember(); duplicate.setTrip(trip); duplicate.setUser(owner);
        assertThatThrownBy(() -> memberRepository.saveAndFlush(duplicate)).isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test void memberCanLeaveAndRejoinButOwnerCannotLeave() {
        join(traveller); memberships.leave(trip.getId(), traveller.getId()); assertThat(trips.isMember(trip.getId(), traveller.getId())).isFalse();
        assertThatThrownBy(() -> itineraries.list(trip.getId(), traveller.getId())).isInstanceOf(AccessDeniedException.class);
        join(traveller); assertThat(trips.isMember(trip.getId(), traveller.getId())).isTrue();
        assertThatThrownBy(() -> memberships.leave(trip.getId(), owner.getId())).isInstanceOf(BusinessException.class);
    }
    @Test void unauthorizedTripEditsFailAndCapacityCannotShrinkBelowMembership() {
        assertThatThrownBy(() -> trips.update(trip.getId(), traveller.getId(), tripForm(4))).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> trips.cancel(trip.getId(), traveller.getId())).isInstanceOf(AccessDeniedException.class);
        join(traveller); assertThatThrownBy(() -> trips.update(trip.getId(), owner.getId(), tripForm(1))).isInstanceOf(BusinessException.class);
    }
    @Test void tripDatesBudgetAndCapacityAreValidated() {
        TripForm form = tripForm(4); form.setEndDate(form.getStartDate().minusDays(1));
        assertThatThrownBy(() -> trips.create(owner, form)).isInstanceOf(BusinessException.class);
        TripForm invalid = tripForm(0); invalid.setBudget(BigDecimal.ZERO);
        assertThatThrownBy(() -> trips.create(owner, invalid)).isInstanceOf(ConstraintViolationException.class);
    }
    @Test void overlappingActivitiesRejectedButAdjacentActivitiesAllowed() {
        itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 10, 12));
        assertThatThrownBy(() -> itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 11, 13))).isInstanceOf(BusinessException.class).hasMessageContaining("overlaps");
        itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 12, 13));
        assertThat(itineraries.list(trip.getId(), owner.getId())).hasSize(2);
    }
    @Test void activitiesMustFitDatesAndEditsCannotStrandExistingActivities() {
        assertThatThrownBy(() -> itineraries.add(trip.getId(), owner.getId(), activity(trip.getEndDate().plusDays(1), 10, 12))).isInstanceOf(BusinessException.class);
        itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 10, 12));
        TripForm edit = tripForm(4); edit.setStartDate(trip.getStartDate().plusDays(1));
        assertThatThrownBy(() -> trips.update(trip.getId(), owner.getId(), edit)).isInstanceOf(BusinessException.class);
    }
    @Test void expenseSummarySplitsRecordedExpensesWithoutDoubleCountingItinerary() {
        join(traveller); join(account("Third")); join(account("Fourth"));
        itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 10, 12));
        ExpenseForm expense = new ExpenseForm(); expense.setDescription("Accommodation"); expense.setAmount(new BigDecimal("10000.00"));
        expenses.add(trip.getId(), owner, expense); ExpenseSummary summary = expenses.summary(trip.getId(), owner.getId());
        assertThat(summary.getTotal()).isEqualByComparingTo("10000.00"); assertThat(summary.getActivityTotal()).isEqualByComparingTo("100.00");
        assertThat(summary.getShares()).hasSize(4).allSatisfy(share -> assertThat(share.getAmount()).isEqualByComparingTo("2500.00"));
    }
    @Test void negativeExpenseAndOutsiderExpenseAreRejected() {
        ExpenseForm form = new ExpenseForm(); form.setDescription("Invalid"); form.setAmount(new BigDecimal("-1"));
        assertThatThrownBy(() -> expenses.add(trip.getId(), owner, form)).isInstanceOf(ConstraintViolationException.class);
        form.setAmount(BigDecimal.ONE);
        assertThatThrownBy(() -> expenses.add(trip.getId(), traveller, form)).isInstanceOf(AccessDeniedException.class);
    }
    @Test void phoneRevealRequiresSharedTripMembershipAndConsent() throws Exception {
        String phone = "+919876543210";
        ProfileForm form = new ProfileForm();
        form.setName(owner.getName());
        form.setBudget(new BigDecimal("10000"));
        form.setTravelStyle(TravelStyle.BACKPACKING);
        form.setPhoneNumber(phone);
        form.setContactVisible(true);
        profiles.update(owner.getId(), form);

        String url = "/trips/" + trip.getId() + "/members/" + owner.getId() + "/contact";
        request(traveller);
        mvc.perform(post(url).with(user(traveller.getEmail())).with(csrf()))
                .andExpect(status().isForbidden());
        assertThatThrownBy(() -> profiles.revealPhone(trip.getId(), owner.getId(), traveller.getId()))
                .isInstanceOf(AccessDeniedException.class);

        JoinRequest request = memberships.list(traveller.getId()).get(0);
        memberships.respond(trip.getId(), request.getId(), owner.getId(), true);
        mvc.perform(get("/trips/" + trip.getId()).with(user(traveller.getEmail())))
                .andExpect(model().attributeDoesNotExist("revealedPhone"))
                .andExpect(model().attribute("sharedContacts", Set.of(owner.getId())));
        mvc.perform(post(url).with(user(traveller.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(post(url).with(user(traveller.getEmail())).with(csrf()))
                .andExpect(status().isOk()).andExpect(model().attribute("revealedPhone", phone));

        form.setContactVisible(false);
        profiles.update(owner.getId(), form);
        mvc.perform(post(url).with(user(traveller.getEmail())).with(csrf()))
                .andExpect(status().isForbidden());
        form.setContactVisible(true);
        profiles.update(owner.getId(), form);
        memberships.leave(trip.getId(), traveller.getId());
        mvc.perform(post(url).with(user(traveller.getEmail())).with(csrf()))
                .andExpect(status().isForbidden());
    }
    @Test void cancellationClosesPendingRequestsAndPreventsFurtherWrites() {
        request(traveller); trips.cancel(trip.getId(), owner.getId());
        assertThat(memberships.list(traveller.getId()).get(0).getStatus()).isEqualTo(RequestStatus.REJECTED);
        assertThatThrownBy(() -> itineraries.add(trip.getId(), owner.getId(), activity(trip.getStartDate(), 10, 12))).isInstanceOf(BusinessException.class);
        assertThat(trips.search("Goa")).noneMatch(card -> card.getTrip().getId().equals(trip.getId()));
    }
    @Test void legacyMembershipRolesAndJoinRequestHistoryAreReadable() {
        JoinRequest request = request(traveller);
        jdbc.update("update trip_members set role = null where trip_id = ?", trip.getId());
        assertThat(trips.isOwner(trip, owner.getId())).isTrue();
        assertThat(trips.members(trip.getId()).get(0).getRole()).isEqualTo(TripMemberRole.ORGANIZER);

        // A legacy organiser invitation must not become a join request.
        jdbc.update("update invitations set request_type = 'INVITATION' where id = ?", request.getId());
        assertThat(memberships.list(traveller.getId())).isEmpty();
        assertThatThrownBy(() -> memberships.respond(trip.getId(), request.getId(), owner.getId(), true))
                .isInstanceOf(com.wonderlink.exceptions.NotFoundException.class);
    }

    @Test void tripExpiresAfterItsEndDateAndRemainsInMemberHistory() {
        jdbc.update("update trips set start_date = ?, end_date = ? where id = ?",
                LocalDate.now().minusDays(1), LocalDate.now(), trip.getId());
        assertThat(trips.get(trip.getId()).getDisplayStatus()).isEqualTo("OPEN");

        jdbc.update("update trips set end_date = ? where id = ?", LocalDate.now().minusDays(1), trip.getId());
        assertThat(trips.search("goa")).noneMatch(card -> card.getTrip().getId().equals(trip.getId()));
        assertThat(trips.get(trip.getId()).getDisplayStatus()).isEqualTo("EXPIRED");
        assertThat(trips.mine(owner.getId())).anyMatch(card -> card.getTrip().getId().equals(trip.getId()));
        assertThatThrownBy(() -> request(traveller)).isInstanceOf(BusinessException.class).hasMessageContaining("ended");
    }

    @Test void authenticationCsrfAndRealLoginAreEnforced() throws Exception {
        mvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/trips/" + trip.getId() + "/cancel").with(user(owner.getEmail()))).andExpect(status().isForbidden());
        mvc.perform(post("/login").with(csrf()).param("email", owner.getEmail().toUpperCase(Locale.ROOT)).param("password", "TestPass123!"))
            .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/dashboard"));
    }
    @Test void formParametersCannotImpersonateAnotherUser() throws Exception {
        mvc.perform(post("/trips/" + trip.getId() + "/cancel").with(user(traveller.getEmail())).with(csrf()).param("id", owner.getId().toString()))
            .andExpect(status().isForbidden());
        assertThat(trips.get(trip.getId()).getStatus()).isEqualTo(TripStatus.OPEN);
    }
    @Test void authenticatedPagesHaveIntegratedModels() throws Exception {
        for (String path : List.of("/dashboard", "/profile", "/trips", "/my-trips", "/join-requests", "/trips/new",
                "/trips/" + trip.getId(), "/trips/" + trip.getId() + "/edit", "/trips/" + trip.getId() + "/itinerary",
                "/trips/" + trip.getId() + "/expenses")) {
            mvc.perform(get(path).with(user(owner.getEmail()))).andExpect(status().isOk());
        }
        mvc.perform(get("/trips/" + trip.getId() + "/itinerary").with(user(traveller.getEmail()))).andExpect(status().isForbidden());
    }
}
