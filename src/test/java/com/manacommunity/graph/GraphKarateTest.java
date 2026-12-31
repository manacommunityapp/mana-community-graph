package com.manacommunity.graph;

import com.intuit.karate.junit5.Karate;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.security.JwtTokenProvider;
import com.manacommunity.common.user.model.AppUser;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GraphKarateTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private EntityManager em;

    @Autowired
    private TransactionTemplate tx;

    @Karate.Test
    Karate graphApi() {
        long ts = System.nanoTime() % 1_000_000_000L;
        AppUser[] usersOut = new AppUser[2];
        tx.executeWithoutResult(status -> {
            Community own = Community.builder().type("APARTMENT").active(true).name("Graph Society " + ts).build();
            em.persist(own);
            AppUser resident = AppUser.builder()
                    .email("res_" + ts + "@graph.test").fullName("Graph Resident").role("MEMBER")
                    .phone("905" + (ts % 10000000L)).passwordHash("x").dateOfBirth(LocalDate.of(1992, 1, 1))
                    .gender("OTHER").isActive(true).community(own).build();
            AppUser admin = AppUser.builder()
                    .email("adm_" + ts + "@graph.test").fullName("Graph Admin").role("ADMIN")
                    .phone("805" + (ts % 10000000L)).passwordHash("x").dateOfBirth(LocalDate.of(1990, 1, 1))
                    .gender("OTHER").isActive(true).community(own).build();
            em.persist(resident);
            em.persist(admin);
            em.flush();
            usersOut[0] = resident;
            usersOut[1] = admin;
        });

        System.setProperty("karate.baseUrl", "http://localhost:" + port);
        System.setProperty("karate.residentToken", jwtTokenProvider.generateToken(usersOut[0]));
        System.setProperty("karate.adminToken", jwtTokenProvider.generateToken(usersOut[1]));
        return Karate.run("classpath:karate/graph.feature");
    }
}
