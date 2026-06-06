package ma.ensias.livrables.dto.encadrant;

import ma.ensias.livrables.domain.Notification;

import java.time.Instant;

/** Vue d'une notification destinee a l'utilisateur connecte. */
public record NotificationDto(
        String id,
        String message,
        String typeEvenement,
        Instant dateEnvoi,
        boolean estLue
) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(
                n.getId(),
                n.getMessage(),
                n.getTypeEvenement(),
                n.getDateEnvoi(),
                n.isEstLue()
        );
    }
}
