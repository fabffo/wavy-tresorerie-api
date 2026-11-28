package fr.wavy.tresorerie.service;

import fr.wavy.tresorerie.configuration.ContexteRequete;
import fr.wavy.tresorerie.modele.AffectationFinancierePiece;
import fr.wavy.tresorerie.modele.PieceRapprochement;
import fr.wavy.tresorerie.repository.PieceRapprochementRepository;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class AffectationFinancierePieceTest {
    private final PieceRapprochementRepository pieces = mock(PieceRapprochementRepository.class);
    private final TresorerieService service = new TresorerieService(null, null, pieces, null, null, null,
            null, null, null, null, null, null, null, mock(PlatformTransactionManager.class));

    @Test
    void affecteUnePieceValideeDeLaSocieteApresValidationExplicite() {
        var contexte = new ContexteRequete(1L, 2L, 3L, List.of("GESTIONNAIRE"), "gestion@example.test");
        var piece = new PieceRapprochement();
        when(pieces.findByIdAndTenantIdAndSocieteInterneId(4L, 1L, 3L)).thenReturn(Optional.of(piece));
        assertThat(piece.getAffectationFinanciere()).isNull();

        service.affecterPieceFinanciere(contexte, 4L, AffectationFinancierePiece.DIRECTE);
        assertThat(piece.getAffectationFinanciere()).isEqualTo(AffectationFinancierePiece.DIRECTE);
        assertThat(piece.getStatut()).isEqualTo("VALIDEE");
        service.affecterPieceFinanciere(contexte, 4L, null);
        assertThat(piece.getAffectationFinanciere()).isNull();

        piece.annuler();
        assertThatThrownBy(() -> service.affecterPieceFinanciere(contexte, 4L, AffectationFinancierePiece.INDIRECTE))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(409));
        assertThatThrownBy(() -> service.affecterPieceFinanciere(contexte, 5L, AffectationFinancierePiece.INDIRECTE))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void refuseLeChangementSansRoleDeGestion() {
        var contexte = new ContexteRequete(1L, 2L, 3L, List.of(), "lecture@example.test");
        assertThatThrownBy(() -> service.affecterPieceFinanciere(contexte, 4L, AffectationFinancierePiece.DIRECTE))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> assertThat(e.getStatusCode().value()).isEqualTo(403));
        verifyNoInteractions(pieces);
    }
}
