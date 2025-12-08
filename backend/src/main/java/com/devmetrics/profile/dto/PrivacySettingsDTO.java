package com.devmetrics.profile.dto;

import com.devmetrics.auth.entity.User.ProfileVisibility;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacySettingsDTO {

    private ProfileVisibility profileVisibility;
    private Boolean showEmailPublicly;
    private Boolean showLocationPublicly;
    private Boolean showCompanyPublicly;
}
