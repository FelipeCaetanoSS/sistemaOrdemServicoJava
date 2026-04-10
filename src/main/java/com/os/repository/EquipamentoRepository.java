package com.os.repository;

import com.os.model.Equipamento;
import java.util.List;
import java.util.Optional;

public interface EquipamentoRepository {
    Equipamento salvar(Equipamento equipamento);
    Optional<Equipamento> buscarPorId(Long id);
    List<Equipamento> buscarTodos();
    void excluirPorId(Long id);
    List<Equipamento> buscarPorAtivo(Boolean ativo);
}