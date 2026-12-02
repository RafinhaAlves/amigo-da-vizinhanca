-- Indexes for performance optimization
-- IDX_Ocorrencia_ConsultaPublica: Composite index for public queries on ocorrencia
CREATE NONCLUSTERED INDEX IDX_Ocorrencia_ConsultaPublica
ON dbo.OCORRENCIA (status, id_categoria, data_registro DESC)
INCLUDE (titulo, endereco_problema);

-- IDX_Morador_Email: Unique index on email for fast lookup
CREATE UNIQUE NONCLUSTERED INDEX IDX_Morador_Email
ON dbo.MORADOR (email);

-- IDX_Ocorrencia_Morador: Foreign key index for ocorrencia->morador
CREATE NONCLUSTERED INDEX IDX_Ocorrencia_Morador
ON dbo.OCORRENCIA (id_morador);

-- IDX_Ocorrencia_Categoria: Foreign key index for ocorrencia->categoria
CREATE NONCLUSTERED INDEX IDX_Ocorrencia_Categoria
ON dbo.OCORRENCIA (id_categoria);

-- IDX_EquipeOcorrencia_Ocorrencia: Foreign key index for equipe_ocorrencia->ocorrencia
CREATE NONCLUSTERED INDEX IDX_EquipeOcorrencia_Ocorrencia
ON dbo.EQUIPE_OCORRENCIA (id_ocorrencia);

-- IDX_EquipeOcorrencia_Equipe: Foreign key index for equipe_ocorrencia->equipe
CREATE NONCLUSTERED INDEX IDX_EquipeOcorrencia_Equipe
ON dbo.EQUIPE_OCORRENCIA (id_equipe);

-- IDX_Atendimento_Ocorrencia: Foreign key index for atendimento->ocorrencia
CREATE NONCLUSTERED INDEX IDX_Atendimento_Ocorrencia
ON dbo.ATENDIMENTO (id_ocorrencia);

-- IDX_Atendimento_Equipe: Foreign key index for atendimento->equipe
CREATE NONCLUSTERED INDEX IDX_Atendimento_Equipe
ON dbo.ATENDIMENTO (id_equipe);

-- IDX_EquipeManutencao_Status: Index for filtering by status
CREATE NONCLUSTERED INDEX IDX_EquipeManutencao_Status
ON dbo.EQUIPE (status_equipe);

-- IDX_EquipeManutencao_Nome_Tipo: Composite unique index for nome_equipe + tipo_servico
CREATE UNIQUE NONCLUSTERED INDEX IDX_EquipeManutencao_Nome_Tipo
ON dbo.EQUIPE (nome_equipe, tipo_servico);