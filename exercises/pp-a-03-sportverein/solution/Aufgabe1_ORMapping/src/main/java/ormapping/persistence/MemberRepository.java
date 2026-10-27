package ormapping.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import ormapping.model.Member;

import java.math.BigDecimal;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByMonthlyFeeGreaterThan(BigDecimal monthlyFee);
}
