CREATE TABLE audit_date_piece_rapprochement (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    piece_id bigint NOT NULL,
    utilisateur_id bigint NOT NULL,
    ancienne_date date NOT NULL,
    nouvelle_date date NOT NULL,
    modifie_le timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP
);
