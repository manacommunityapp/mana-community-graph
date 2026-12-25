package com.manacommunity.graph.controller;

import com.manacommunity.common.security.TenantAccessGuard;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.graph.dto.CommunityTrendDto;
import com.manacommunity.graph.dto.SmartSearchResultDto;
import com.manacommunity.graph.service.CommunityDiscoveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/graph/discover")
@RequiredArgsConstructor
public class DiscoveryController {

    private final CommunityDiscoveryService discoveryService;

    @GetMapping("/search")
    public ResponseEntity<SmartSearchResultDto> searchCommunity(
            @RequestParam String q,
            @AuthenticationPrincipal UserPrincipal principal) {
        Long userId = TenantAccessGuard.userId(principal);
        Long communityId = TenantAccessGuard.ownCommunityId(principal);
        return ResponseEntity.ok(discoveryService.searchCommunity(userId, communityId, q));
    }

    @GetMapping("/inter-community")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','COMMUNITY_ADMIN')")
    public ResponseEntity<SmartSearchResultDto> searchInterCommunity(
            @RequestParam String q,
            @AuthenticationPrincipal UserPrincipal principal) {
        TenantAccessGuard.userId(principal);
        return ResponseEntity.ok(discoveryService.searchInterCommunity(q));
    }

    @GetMapping("/skills")
    public ResponseEntity<List<CommunityTrendDto>> getTopSkills(
            @AuthenticationPrincipal UserPrincipal principal) {
        Long communityId = TenantAccessGuard.ownCommunityId(principal);
        return ResponseEntity.ok(discoveryService.getTopSkills(communityId));
    }
}
