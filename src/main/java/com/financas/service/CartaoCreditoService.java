package com.financas.service;

import com.financas.dto.cartao.CartaoCreditoCreateDTO;
import com.financas.dto.cartao.CartaoCreditoResponseDTO;
import com.financas.dto.cartao.CartaoCreditoUpdateDTO;
import com.financas.entity.CartaoCredito;
import com.financas.entity.Categoria;
import com.financas.enums.BandeiraCartao;
import com.financas.repository.CartaoCreditoRepository;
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
public class CartaoCreditoService {

    private final CartaoCreditoRepository cartaoCreditoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public CartaoCreditoResponseDTO criar(CartaoCreditoCreateDTO createDTO) {
        log.info("Criando novo cartão de crédito: {}", createDTO.getNome());

        // Verificar se já existe cartão com o mesmo nome
        cartaoCreditoRepository.findByNomeIgnoreCase(createDTO.getNome())
                .ifPresent(cartao -> {
                    throw new RuntimeException("Já existe um cartão com o nome: " + createDTO.getNome());
                });

        // Buscar categoria
        Categoria categoria = categoriaRepository.findById(createDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + createDTO.getIdCategoria()));

        CartaoCredito cartaoCredito = CartaoCredito.builder()
                .nome(createDTO.getNome())
                .bandeira(createDTO.getBandeira())
                .limiteTotal(createDTO.getLimiteTotal())
                .diaVencimento(createDTO.getDiaVencimento())
                .melhorDiaCompra(createDTO.getMelhorDiaCompra())
                .finalCartao(createDTO.getFinalCartao())
                .ativo(createDTO.getAtivo() != null ? createDTO.getAtivo() : true)
                .categoria(categoria)
                .build();

        CartaoCredito cartaoSalvo = cartaoCreditoRepository.save(cartaoCredito);
        log.info("Cartão de crédito criado com ID: {}", cartaoSalvo.getIdCartao());

        return converterParaResponseDTO(cartaoSalvo);
    }

    @Transactional(readOnly = true)
    public List<CartaoCreditoResponseDTO> listarTodos() {
        log.info("Listando todos os cartões de crédito");
        return cartaoCreditoRepository.findAllWithCategoriaOrderByNome()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CartaoCreditoResponseDTO> listarAtivos() {
        log.info("Listando cartões de crédito ativos");
        return cartaoCreditoRepository.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CartaoCreditoResponseDTO buscarPorId(Long id) {
        log.info("Buscando cartão de crédito por ID: {}", id);
        CartaoCredito cartaoCredito = cartaoCreditoRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + id));

        return converterParaResponseDTO(cartaoCredito);
    }

    @Transactional(readOnly = true)
    public List<CartaoCreditoResponseDTO> listarPorBandeira(BandeiraCartao bandeira) {
        log.info("Listando cartões de crédito por bandeira: {}", bandeira);
        return cartaoCreditoRepository.findByBandeira(bandeira)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CartaoCreditoResponseDTO> buscarPorNome(String nome) {
        log.info("Buscando cartões de crédito por nome: {}", nome);
        return cartaoCreditoRepository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CartaoCreditoResponseDTO> listarPorDiaVencimento(Integer diaVencimento) {
        log.info("Listando cartões de crédito por dia de vencimento: {}", diaVencimento);
        return cartaoCreditoRepository.findByDiaVencimentoAndAtivoTrue(diaVencimento)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CartaoCreditoResponseDTO atualizar(Long id, CartaoCreditoUpdateDTO updateDTO) {
        log.info("Atualizando cartão de crédito ID: {}", id);

        CartaoCredito cartaoCredito = cartaoCreditoRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + id));

        // Verificar se o nome foi alterado e se já existe outro cartão com o mesmo nome
        if (updateDTO.getNome() != null && !updateDTO.getNome().equals(cartaoCredito.getNome())) {
            cartaoCreditoRepository.findByNomeIgnoreCase(updateDTO.getNome())
                    .ifPresent(cartaoExistente -> {
                        if (!cartaoExistente.getIdCartao().equals(id)) {
                            throw new RuntimeException("Já existe um cartão com o nome: " + updateDTO.getNome());
                        }
                    });
            cartaoCredito.setNome(updateDTO.getNome());
        }

        if (updateDTO.getBandeira() != null) {
            cartaoCredito.setBandeira(updateDTO.getBandeira());
        }

        if (updateDTO.getLimiteTotal() != null) {
            cartaoCredito.setLimiteTotal(updateDTO.getLimiteTotal());
        }

        if (updateDTO.getDiaVencimento() != null) {
            cartaoCredito.setDiaVencimento(updateDTO.getDiaVencimento());
        }

        if (updateDTO.getMelhorDiaCompra() != null) {
            cartaoCredito.setMelhorDiaCompra(updateDTO.getMelhorDiaCompra());
        }

        if (updateDTO.getFinalCartao() != null) {
            cartaoCredito.setFinalCartao(updateDTO.getFinalCartao());
        }

        if (updateDTO.getAtivo() != null) {
            cartaoCredito.setAtivo(updateDTO.getAtivo());
        }

        // Atualizar categoria se fornecida
        if (updateDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(updateDTO.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + updateDTO.getIdCategoria()));
            cartaoCredito.setCategoria(categoria);
        }

        CartaoCredito cartaoAtualizado = cartaoCreditoRepository.save(cartaoCredito);
        log.info("Cartão de crédito atualizado com sucesso");

        return converterParaResponseDTO(cartaoAtualizado);
    }

    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo cartão de crédito ID: {}", id);

        CartaoCredito cartaoCredito = cartaoCreditoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + id));

        cartaoCreditoRepository.delete(cartaoCredito);
        log.info("Cartão de crédito excluído com sucesso");
    }

    @Transactional
    public CartaoCreditoResponseDTO inativar(Long id) {
        log.info("Inativando cartão de crédito ID: {}", id);

        CartaoCredito cartaoCredito = cartaoCreditoRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + id));

        cartaoCredito.setAtivo(false);
        CartaoCredito cartaoInativado = cartaoCreditoRepository.save(cartaoCredito);
        log.info("Cartão de crédito inativado com sucesso");

        return converterParaResponseDTO(cartaoInativado);
    }

    @Transactional
    public CartaoCreditoResponseDTO ativar(Long id) {
        log.info("Ativando cartão de crédito ID: {}", id);

        CartaoCredito cartaoCredito = cartaoCreditoRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + id));

        cartaoCredito.setAtivo(true);
        CartaoCredito cartaoAtivado = cartaoCreditoRepository.save(cartaoCredito);
        log.info("Cartão de crédito ativado com sucesso");

        return converterParaResponseDTO(cartaoAtivado);
    }

    private CartaoCreditoResponseDTO converterParaResponseDTO(CartaoCredito cartaoCredito) {
        CartaoCreditoResponseDTO.CategoriaSimplificadaDTO categoriaDTO = null;

        if (cartaoCredito.getCategoria() != null) {
            categoriaDTO = CartaoCreditoResponseDTO.CategoriaSimplificadaDTO.builder()
                    .idCategoria(cartaoCredito.getCategoria().getIdCategoria())
                    .nome(cartaoCredito.getCategoria().getNome())
                    .tipo(cartaoCredito.getCategoria().getTipo().name())
                    .build();
        }

        return CartaoCreditoResponseDTO.builder()
                .idCartao(cartaoCredito.getIdCartao())
                .nome(cartaoCredito.getNome())
                .bandeira(cartaoCredito.getBandeira())
                .limiteTotal(cartaoCredito.getLimiteTotal())
                .diaVencimento(cartaoCredito.getDiaVencimento())
                .melhorDiaCompra(cartaoCredito.getMelhorDiaCompra())
                .finalCartao(cartaoCredito.getFinalCartao())
                .ativo(cartaoCredito.getAtivo())
                .categoria(categoriaDTO)
                .dtInclusao(cartaoCredito.getDtInclusao())
                .dtAlteracao(cartaoCredito.getDtAlteracao())
                .build();
    }
}