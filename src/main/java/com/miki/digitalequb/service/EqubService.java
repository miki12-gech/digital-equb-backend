package com.miki.digitalequb.service;

import com.miki.digitalequb.dto.EqubCreateRequest;
import com.miki.digitalequb.dto.EqubDetailsResponse;
import com.miki.digitalequb.dto.JoinEqubRequest;
import com.miki.digitalequb.dto.PaymentRequest;
import com.miki.digitalequb.entity.*;
import com.miki.digitalequb.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class EqubService {

    private final EqubGroupRepository equbGroupRepository;
    private final UserRepository userRepository;
    private final EqubMemberRepository equbMemberRepository;
    private final EqubRoundRepository equbRoundRepository;
    private final PaymentRepository paymentRepository;
    private final ChapaService chapaService;

    // 1. Create Equb (ሁልጊዜ PENDING ሆኖ ይፈጠራል)
    public EqubGroup createEqubGroup(EqubCreateRequest request) {
        User creator = userRepository.findById(request.getCreatedByUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        EqubGroup equbGroup = new EqubGroup();
        equbGroup.setName(request.getName());
        equbGroup.setDescription(request.getDescription());
        equbGroup.setAmountPerRound(request.getAmountPerRound());
        equbGroup.setMaxMembers(request.getMaxMembers());
        equbGroup.setEqubType(request.getEqubType());
        equbGroup.setStartDate(request.getStartDate());
        equbGroup.setCreatedBy(creator);
        equbGroup.setStatus(EqubStatus.PENDING); // አድሚን እስኪያጸድቀው PENDING ነው
        return equbGroupRepository.save(equbGroup);
    }

    // 2. Approve Equb (ለአድሚን ብቻ - PENDING ወደ OPEN ይቀይራል)
    public String approveEqub(Long equbId) {
        EqubGroup equbGroup = equbGroupRepository.findById(equbId)
                .orElseThrow(() -> new RuntimeException("Equb not found"));
        equbGroup.setStatus(EqubStatus.OPEN); // አሁን ሰዎች መግባት ይችላሉ
        equbGroupRepository.save(equbGroup);
        return "እቁቡ ጸድቋል፣ አሁን አባላት መቀላቀል ይችላሉ።";
    }

    // 3. Join Equb (OPEN ከሆነ ብቻ ነው የሚፈቀደው)
    public String joinEqub(JoinEqubRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        EqubGroup equbGroup = equbGroupRepository.findById(request.getEqubGroupId())
                .orElseThrow(() -> new RuntimeException("Equb Group not found"));

        if (equbGroup.getStatus() != EqubStatus.OPEN) {
            throw new RuntimeException("ይህ እቁብ ገና በአድሚን አልጸደቀም ወይም ተጀምሯል።");
        }

        if (equbMemberRepository.existsByUserAndEqubGroup(user, equbGroup)) {
            throw new RuntimeException("አስቀድመው አባል ነዎት።");
        }

        if (equbMemberRepository.countByEqubGroup(equbGroup) >= equbGroup.getMaxMembers()) {
            throw new RuntimeException("እቁቡ ሞልቷል።");
        }

        EqubMember member = new EqubMember();
        member.setUser(user);
        member.setEqubGroup(equbGroup);
        equbMemberRepository.save(member);
        return "ተቀላቅለዋል!";
    }

    // 4. Start Equb (OPEN ከሆነ ብቻ ነው የሚፈቀደው)
    public String startEqub(Long equbId) {
        EqubGroup equbGroup = equbGroupRepository.findById(equbId)
                .orElseThrow(() -> new RuntimeException("Equb not found"));

        if (equbGroup.getStatus() != EqubStatus.OPEN) {
            throw new RuntimeException("እቁቡ መጀመሪያ መጽደቅ አለበት።");
        }

        if (equbMemberRepository.countByEqubGroup(equbGroup) < 2) {
            throw new RuntimeException("ቢያንስ 2 አባል ያስፈልጋል።");
        }

        equbGroup.setStatus(EqubStatus.ACTIVE);
        equbGroupRepository.save(equbGroup);
        return "እቁቡ ተጀምሯል!";
    }

    // 5. Delete Equb (ለአድሚን - ሁሉንም ተያያዥ ዳታዎች ያጠፋል)
    @Transactional
    public void deleteEqub(Long equbId) {
        EqubGroup equbGroup = equbGroupRepository.findById(equbId)
                .orElseThrow(() -> new RuntimeException("Equb not found"));

        // ቅደም ተከተሉ ለዳታቤዝ ጤንነት ወሳኝ ነው
        paymentRepository.deleteByEqubGroup(equbGroup);    // 1. መጀመሪያ ክፍያዎችን አጥፋ
        equbRoundRepository.deleteByEqubGroup(equbGroup);  // 2. የእጣ ታሪክን አጥፋ
        equbMemberRepository.deleteByEqubGroup(equbGroup); // 3. አባላቱን አጥፋ
        equbGroupRepository.delete(equbGroup);             // 4. በመጨረሻ እቁቡን አጥፋ
    }

    // 6. Initiate Payment (ደጋግሞ እንዳይከፍል ቼክ ያደርጋል)
    public String initiatePayment(PaymentRequest request) {
        User user = userRepository.findById(request.getUserId()).orElseThrow();
        EqubGroup equbGroup = equbGroupRepository.findById(request.getEqubGroupId()).orElseThrow();

        int nextRound = equbGroup.getCurrentRound() + 1;

        // ቼክ፡ ለዚህ ዙር አስቀድሞ ከፍሏል?
        if (paymentRepository.existsByUserAndEqubGroupAndRoundNumber(user, equbGroup, nextRound)) {
            throw new RuntimeException("ለዚህ ዙር አስቀድመው ከፍለዋል።");
        }

        String txRef = "equb-u" + user.getId() + "-g" + equbGroup.getId() + "-r" + nextRound + "-" + System.currentTimeMillis();
        return chapaService.initializePayment(
                equbGroup.getAmountPerRound(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                txRef
        );
    }

    // 7. Verify and Record Payment
    @Transactional
    public String verifyAndRecordPayment(String txRef) {
        if (!chapaService.verifyPayment(txRef)) {
            throw new RuntimeException("Verification failed.");
        }

        String[] parts = txRef.split("-");
        Long userId = Long.parseLong(parts[1].substring(1));
        Long groupId = Long.parseLong(parts[2].substring(1));
        int roundNumber = Integer.parseInt(parts[3].substring(1));

        User user = userRepository.findById(userId).orElseThrow();
        EqubGroup group = equbGroupRepository.findById(groupId).orElseThrow();

        if (!paymentRepository.existsByUserAndEqubGroupAndRoundNumber(user, group, roundNumber)) {
            Payment payment = new Payment();
            payment.setUser(user);
            payment.setEqubGroup(group);
            payment.setRoundNumber(roundNumber);
            payment.setAmount(group.getAmountPerRound());
            paymentRepository.save(payment);
        }
        return "ክፍያው ተመዝግቧል!";
    }

    // 8. Draw Winner (በየዙሩ አንድ አሸናፊ ብቻ መኖሩን ያረጋግጣል)
    @Transactional
    public User drawWinner(Long equbId) {
        EqubGroup equbGroup = equbGroupRepository.findById(equbId).orElseThrow();
        int nextRound = equbGroup.getCurrentRound() + 1;

        // ቼክ፡ ለዚህ ዙር አስቀድሞ አሸናፊ ወጥቷል?
        if (equbRoundRepository.existsByEqubGroupAndRoundNumber(equbGroup, nextRound)) {
            throw new RuntimeException("ለዚህ ዙር አስቀድሞ አሸናፊ ወጥቷል።");
        }

        long totalMembers = equbMemberRepository.countByEqubGroup(equbGroup);
        long totalPaid = paymentRepository.countByEqubGroupAndRoundNumber(equbGroup, nextRound);

        if (totalPaid < totalMembers) {
            throw new RuntimeException("ሁሉም አባላት አልከፈሉም። (" + totalPaid + "/" + totalMembers + ")");
        }

        List<EqubMember> eligibleMembers = equbMemberRepository.findByEqubGroupAndHasWonFalse(equbGroup);
        if (eligibleMembers.isEmpty()) {
            equbGroup.setStatus(EqubStatus.COMPLETED);
            equbGroupRepository.save(equbGroup);
            throw new RuntimeException("ሁሉም አባላት ደርሷቸዋል።");
        }

        Collections.shuffle(eligibleMembers);
        EqubMember winnerMember = eligibleMembers.get(0);

        winnerMember.setHasWon(true);
        equbMemberRepository.save(winnerMember);

        equbGroup.setCurrentRound(nextRound);
        equbGroup.setLastDrawDate(LocalDateTime.now());
        equbGroupRepository.save(equbGroup);

        EqubRound round = new EqubRound();
        round.setEqubGroup(equbGroup);
        round.setWinner(winnerMember.getUser());
        round.setRoundNumber(nextRound);
        equbRoundRepository.save(round);

        return winnerMember.getUser();
    }

    // 9. Get all available (Pending & Open) Equbs
    public List<EqubGroup> getAllAvailableEqubs() {
        return equbGroupRepository.findAll().stream()
                .filter(g -> g.getStatus() == EqubStatus.PENDING || g.getStatus() == EqubStatus.OPEN)
                .toList();
    }

    // 10. Get Equbs a specific user has joined
    public List<EqubGroup> getMyJoinedEqubs(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return equbMemberRepository.findByUser(user).stream()
                .map(EqubMember::getEqubGroup)
                .toList();
    }

    // 11. Get detailed info about an Equb (የክፍያ ሁኔታን ጨምሮ)
    public EqubDetailsResponse getEqubDetails(Long equbId, Long userId) {
        EqubGroup group = equbGroupRepository.findById(equbId).orElseThrow();
        List<EqubMember> members = equbMemberRepository.findByEqubGroup(group);
        List<EqubRound> history = equbRoundRepository.findByEqubGroupOrderByRoundNumberDesc(group);

        boolean hasPaid = false;
        if (userId != null) {
            User user = userRepository.findById(userId).orElseThrow();
            hasPaid = paymentRepository.existsByUserAndEqubGroupAndRoundNumber(user, group, group.getCurrentRound() + 1);
        }

        return new EqubDetailsResponse(group, members, history, hasPaid);
    }
}