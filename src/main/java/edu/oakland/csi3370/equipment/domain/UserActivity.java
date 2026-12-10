package edu.oakland.csi3370.equipment.domain;

import java.util.List;
import java.util.Objects;

public class UserActivity {

    private final Long userId;
    private final List<Long> activeReservationIds;
    private final List<Long> activeCheckoutIds;

    public UserActivity(Long userId, List<Long> activeReservationIds, List<Long> activeCheckoutIds) {
        this.userId = Objects.requireNonNull(userId);
        this.activeReservationIds
                = activeReservationIds == null ? List.of() : List.copyOf(activeReservationIds);
        this.activeCheckoutIds
                = activeCheckoutIds == null ? List.of() : List.copyOf(activeCheckoutIds);
    }

    public Long getUserId() {
        return userId;
    }

    public List<Long> getActiveReservationIds() {
        return activeReservationIds;
    }

    public List<Long> getActiveCheckoutIds() {
        return activeCheckoutIds;
    }
}
