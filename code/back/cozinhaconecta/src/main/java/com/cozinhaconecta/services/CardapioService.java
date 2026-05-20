package com.cozinhaconecta.services;

import com.cozinhaconecta.dtos.ItemCardapioRequestDTO;
import com.cozinhaconecta.dtos.ItemCardapioResponseDTO;
import com.cozinhaconecta.handlers.ResourceNotFoundException;
import com.cozinhaconecta.models.ItemCardapio;
import com.cozinhaconecta.repositories.ItemCardapioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
public class CardapioService {

    private final ItemCardapioRepository itemCardapioRepository;
    private final FileStorageService fileStorageService;

    @Autowired
    public CardapioService(ItemCardapioRepository itemCardapioRepository,
                           FileStorageService fileStorageService) {
        this.itemCardapioRepository = itemCardapioRepository;
        this.fileStorageService = fileStorageService;
    }

    public ItemCardapioResponseDTO criarItem(ItemCardapioRequestDTO requestDTO) {
        ItemCardapio novoItem = new ItemCardapio(
                requestDTO.getNome(),
                requestDTO.getDescricao(),
                requestDTO.getPreco(),
                requestDTO.getNomesModificadores(),
                requestDTO.getPrecosModificadores()
        );
        novoItem.setImagemUrl(requestDTO.getImagemUrl());

        ItemCardapio itemSalvo = itemCardapioRepository.save(novoItem);
        return toResponseDTO(itemSalvo);
    }

    public List<ItemCardapioResponseDTO> listarItens() {
        return itemCardapioRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    public void deletarItem(String id) {
        if (!itemCardapioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item do cardápio não encontrado com o ID: " + id);
        }
        itemCardapioRepository.deleteById(id);
    }

    public Optional<ItemCardapio> buscarPorId(String id) {
        return itemCardapioRepository.findById(id);
    }

    public Optional<ItemCardapio> buscarPorNome(String nome) {
        return itemCardapioRepository.findByNome(nome);
    }

    public ItemCardapioResponseDTO atualizarItem(String id, ItemCardapioRequestDTO requestDTO) {
        ItemCardapio item = itemCardapioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do cardápio não encontrado com o ID: " + id));

        item.setNome(requestDTO.getNome());
        item.setDescricao(requestDTO.getDescricao());
        item.setPreco(requestDTO.getPreco());
        item.setNomesModificadores(requestDTO.getNomesModificadores());
        item.setPrecosModificadores(requestDTO.getPrecosModificadores());

        if (requestDTO.getImagemUrl() != null) {
            item.setImagemUrl(requestDTO.getImagemUrl());
        }

        ItemCardapio itemSalvo = itemCardapioRepository.save(item);
        return toResponseDTO(itemSalvo);
    }

    public ItemCardapioResponseDTO uploadImagem(String id, MultipartFile arquivo) {
        ItemCardapio item = itemCardapioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do cardápio não encontrado com o ID: " + id));

        String url = fileStorageService.salvarParaItem(id, arquivo);
        item.setImagemUrl(url);

        ItemCardapio salvo = itemCardapioRepository.save(item);
        return toResponseDTO(salvo);
    }

    private ItemCardapioResponseDTO toResponseDTO(ItemCardapio item) {
        ItemCardapioResponseDTO dto = new ItemCardapioResponseDTO();
        dto.setId(item.getId());
        dto.setNome(item.getNome());
        dto.setDescricao(item.getDescricao());
        dto.setPreco(item.getPreco());
        dto.setNomesModificadores(item.getNomesModificadores());
        dto.setPrecosModificadores(item.getPrecosModificadores());
        dto.setImagemUrl(item.getImagemUrl());
        return dto;
    }
}