ALTER TABLE piece_rapprochement ADD COLUMN affectation_financiere VARCHAR(24)
    CHECK (affectation_financiere IN ('DIRECTE', 'INDIRECTE', 'PRODUIT', 'HORS_RESULTAT', 'A_VERIFIER'));
