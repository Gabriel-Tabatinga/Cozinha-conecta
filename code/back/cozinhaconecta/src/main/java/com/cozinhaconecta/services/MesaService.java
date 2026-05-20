package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.MesaRequestDTO;
import com.cozinhaconecta.models.Mesa;
import com.cozinhaconecta.models.MesaStatus;
import com.cozinhaconecta.repositories.MesaRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MesaService {

    private final MesaRepository mesaRepository;

    public MesaService(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    public List<Mesa> listarMesas() {
        return mesaRepository.findAll();
    }

    public List<Mesa> listarMesasLivres() {
        return mesaRepository.findByStatus(MesaStatus.LIVRE);
    }

    public Mesa criarMesa(MesaRequestDTO dto) {
        // Converte o DTO para a entidade Mesa
        Mesa mesa = new Mesa();
        mesa.setNumero(dto.numero());
        mesa.setNome(dto.nome());
        mesa.setCapacidade(dto.capacidade());
        
        // Define status padrão se não for fornecido
        if (dto.status() == null) {
            mesa.setStatus(MesaStatus.LIVRE);
        } else {
            mesa.setStatus(dto.status());
        }

        // Tenta salvar no banco
        try {
            return mesaRepository.save(mesa);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Já existe uma mesa com este número: " + mesa.getNumero());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar mesa: " + e.getMessage(), e);
        }
    }

    // Função de Atualização de Mesa
    public Mesa atualizarMesa(String id, MesaRequestDTO dto) {
        // 1. Encontra a mesa existente ou lança um erro
        Mesa mesaExistente = mesaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mesa com ID " + id + " não encontrada."));

        // 2. Verifica se o 'numero' mudou e se o NOVO número já existe em OUTRA mesa
        if (!mesaExistente.getNumero().equals(dto.numero())) {
            Optional<Mesa> mesaComNovoNumero = mesaRepository.findByNumero(dto.numero());
            
            // Se o número novo existe E pertence a um ID diferente do que estamos editando
            if (mesaComNovoNumero.isPresent() && !mesaComNovoNumero.get().getId().equals(id)) {
                throw new IllegalArgumentException("O número de mesa '" + dto.numero() + "' já está em uso.");
            }
        }

        // 3. Atualiza os dados da mesa encontrada com os dados do DTO
        mesaExistente.setNumero(dto.numero());
        mesaExistente.setNome(dto.nome());
        mesaExistente.setCapacidade(dto.capacidade());
        mesaExistente.setStatus(dto.status());

        // 4. Salva as alterações no banco
        return mesaRepository.save(mesaExistente);
    }
    // --- FIM DA NOVA FUNÇÃO ---


    public Optional<Mesa> buscarPorNumero(String numero) {
        return mesaRepository.findByNumero(numero);
    }

    public Optional<Mesa> buscarPorId(String id) {
        return mesaRepository.findById(id);
    }

    public Mesa atualizarMesa(Mesa mesa) {
        return mesaRepository.save(mesa);
    }

    public Optional<Mesa> alterarStatusMesa(String numero, MesaStatus novoStatus) {
        return mesaRepository.findByNumero(numero).map(mesa -> {
            mesa.setStatus(novoStatus);
            return mesaRepository.save(mesa);
        });
    }

    public Optional<Mesa> ocuparMesa(String numero) {
        return alterarStatusMesa(numero, MesaStatus.OCUPADA);
    }

    public Optional<Mesa> liberarMesa(String numero) {
        return alterarStatusMesa(numero, MesaStatus.LIVRE);
    }

    public boolean deletarMesa(String id) {
        if (mesaRepository.existsById(id)) {
            mesaRepository.deleteById(id);
            return true;
        }
        return false;
    }
}