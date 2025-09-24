package com.financas.service;

import com.financas.dto.categoria.CategoriaCreateDTO;
import com.financas.dto.categoria.CategoriaResponseDTO;
import com.financas.dto.categoria.CategoriaUpdateDTO;
import com.financas.entity.Categoria;
import com.financas.enums.TipoCategoria;
import com.financas.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional
    public CategoriaResponseDTO criar(CategoriaCreateDTO createDTO) {
        log.info("Criando nova categoria: {}", createDTO.getNome());

        // Verificar se já existe categoria com o mesmo nome
        categoriaRepository.findByNomeIgnoreCase(createDTO.getNome())
                .ifPresent(categoria -> {
                    throw new RuntimeException("Já existe uma categoria com o nome: " + createDTO.getNome());
                });

        Categoria categoria = Categoria.builder()
                .tipo(createDTO.getTipo())
                .nome(createDTO.getNome())
                .build();

        Categoria categoriaSalva = categoriaRepository.save(categoria);
        log.info("Categoria criada com ID: {}", categoriaSalva.getIdCategoria());

        return converterParaResponseDTO(categoriaSalva);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarTodas() {
        log.info("Listando todas as categorias");
        return categoriaRepository.findAllOrderByNome()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Long id) {
        log.info("Buscando categoria por ID: {}", id);
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + id));

        return converterParaResponseDTO(categoria);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listarPorTipo(TipoCategoria tipo) {
        log.info("Listando categorias por tipo: {}", tipo);
        return categoriaRepository.findByTipo(tipo)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoriaResponseDTO atualizar(Long id, CategoriaUpdateDTO updateDTO) {
        log.info("Atualizando categoria ID: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + id));

        // Verificar se o nome foi alterado e se já existe outra categoria com o mesmo nome
        if (updateDTO.getNome() != null && !updateDTO.getNome().equals(categoria.getNome())) {
            categoriaRepository.findByNomeIgnoreCase(updateDTO.getNome())
                    .ifPresent(categoriaExistente -> {
                        if (!categoriaExistente.getIdCategoria().equals(id)) {
                            throw new RuntimeException("Já existe uma categoria com o nome: " + updateDTO.getNome());
                        }
                    });
            categoria.setNome(updateDTO.getNome());
        }

        if (updateDTO.getTipo() != null) {
            categoria.setTipo(updateDTO.getTipo());
        }

        Categoria categoriaAtualizada = categoriaRepository.save(categoria);
        log.info("Categoria atualizada com sucesso");

        return converterParaResponseDTO(categoriaAtualizada);
    }

    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo categoria ID: {}", id);

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + id));

        categoriaRepository.delete(categoria);
        log.info("Categoria excluída com sucesso");
    }

    private CategoriaResponseDTO converterParaResponseDTO(Categoria categoria) {
        return CategoriaResponseDTO.builder()
                .idCategoria(categoria.getIdCategoria())
                .tipo(categoria.getTipo())
                .nome(categoria.getNome())
                .dtInclusao(categoria.getDtInclusao())
                .dtAlteracao(categoria.getDtAlteracao())
                .build();
    }
}