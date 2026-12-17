package com.pandafood.dto.admin;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminOverviewStatsResponse {

    private int totalUsers;
    private int totalOwners;
    private int totalPlaces;
    private String usersGrowth;
    private String ownersGrowth;
    private String placesGrowth;
}
