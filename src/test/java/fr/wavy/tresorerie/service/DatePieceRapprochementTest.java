package fr.wavy.tresorerie.service;

import fr.wavy.tresorerie.configuration.ContexteRequete;
import org.springframework.jdbc.core.JdbcTemplate;
import fr.wavy.tresorerie.modele.PieceRapprochement;
import fr.wavy.tresorerie.repository.PieceRapprochementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DatePieceRapprochementTest {
    private final PieceRapprochementRepository pieces = mock(PieceRapprochementRepository.class);
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final TresorerieService service = new TresorerieService(null, null, pieces, jdbc, null, null,
            null, null, null, null, null, null, null, mock(PlatformTransactionManager.class));

    @Test
    void modifieUniquementLaDateDeLaPieceValideeEtJournaliseLeChangement() {
        var contexte = new ContexteRequete(1L, 2L, 3L, List.of("GESTIONNAIRE"), "gestion@example.test");
        var piece = new PieceRapprochement();
        var initiale = LocalDate.of(2026, 1, 26);
        var nouvelle = LocalDate.of(2026, 2, 1);
        piece.setDatePiece(initiale);
        piece.setOperationBancaireId(15L);
        piece.setTiersId(42L);
        when(pieces.verrouillerPourModifierDate(4L, 1L, 3L)).thenReturn(Optional.of(piece));

        service.modifierDatePiece(contexte, 4L, nouvelle);
        service.modifierDatePiece(contexte, 4L, nouvelle);
        assertThat(piece.getDatePiece()).isEqualTo(nouvelle);
        assertThat(piece.getOperationBancaireId()).isEqualTo(15L);
        assertThat(piece.getTiersId()).isEqualTo(42L);
        assertThat(piece.getStatut()).isEqualTo("VALIDEE");
        verify(jdbc).update(contains("insert into audit_date_piece_rapprochement"), eq(4L), eq(2L), eq(initiale), eq(nouvelle));

        piece.annuler();
        assertThatThrownBy(() -> service.modifierDatePiece(contexte, 4L, initiale))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(409));
        assertThatThrownBy(() -> service.modifierDatePiece(contexte, 5L, initiale))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void refuseLeChangementSansRoleDeGestion() {
        var contexte = new ContexteRequete(1L, 2L, 3L, List.of(), "lecture@example.test");
        assertThatThrownBy(() -> service.modifierDatePiece(contexte, 4L, LocalDate.of(2026, 2, 1)))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(403));
        verifyNoInteractions(pieces, jdbc);
    }
}
