package com.os.repository;

import com.os.model.OrdemServico;
import com.os.model.Status;
import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository {
    OrdemServico salvar(OrdemServico ordemServico);
    Optional<OrdemServico> buscarPorId(Long id);
    List<OrdemServico> buscarTodas();
    List<OrdemServico> buscarPorStatus(Status status);
    List<OrdemServico> buscarPorTecnicoId(Long tecnicoId);
}