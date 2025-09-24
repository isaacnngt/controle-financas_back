package com.financas.service;

import com.financas.dto.contafixa.ContaFixaCreateDTO;
import com.financas.dto.contafixa.ContaFixaResponseDTO;
import com.financas.dto.contafixa.ContaFixaResumoDTO;
import com.financas.dto.contafixa.ContaFixaUpdateDTO;
import com.financas.entity.ContaFixa;
import com.financas.entity.Categoria;
import com.financas.repository.ContaFixaRepository;
import com.financas.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContaFixaService {

    private final ContaFixaRepository contaFixaRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public ContaFixaResponseDTO criar(ContaFixaCreateDTO createDTO) {
        log.info("Criando nova conta fixa: {}", createDTO.getNome());

        // Verificar se já existe conta fixa com o mesmo nome
        contaFixaRepository.findByNomeIgnoreCase(createDTO.getNome())
                .ifPresent(contaFixa -> {
                    throw new RuntimeException("Já existe uma conta fixa com o nome: " + createDTO.getNome());
                });

        // Buscar categoria
        Categoria categoria = categoriaRepository.findById(createDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + createDTO.getIdCategoria()));

        ContaFixa contaFixa = ContaFixa.builder()
                .nome(createDTO.getNome())
                .valorEstimado(createDTO.getValorEstimado())
                .diaVencimento(createDTO.getDiaVencimento())
                .recorrente(createDTO.getRecorrente() != null ? createDTO.getRecorrente() : true)
                .categoria(categoria)
                .build();

        ContaFixa contaFixaSalva = contaFixaRepository.save(contaFixa);
        log.info("Conta fixa criada com ID: {}", contaFixaSalva.getIdContaFixa());

        return converterParaResponseDTO(contaFixaSalva);
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarTodas() {
        log.info("Listando todas as contas fixas");
        return contaFixaRepository.findAllWithCategoriaOrderByNome()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarRecorrentes() {
        log.info("Listando contas fixas recorrentes");
        return contaFixaRepository.findByRecorrenteTrueOrderByNomeAsc()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ContaFixaResponseDTO buscarPorId(Long id) {
        log.info("Buscando conta fixa por ID: {}", id);
        ContaFixa contaFixa = contaFixaRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + id));

        return converterParaResponseDTO(contaFixa);
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> buscarPorNome(String nome) {
        log.info("Buscando contas fixas por nome: {}", nome);
        return contaFixaRepository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarPorDiaVencimento(Integer diaVencimento) {
        log.info("Listando contas fixas por dia de vencimento: {}", diaVencimento);
        return contaFixaRepository.findByDiaVencimentoAndRecorrenteTrue(diaVencimento)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarPorPeriodoVencimento(Integer diaInicio, Integer diaFim) {
        log.info("Listando contas fixas que vencem entre {} e {}", diaInicio, diaFim);
        return contaFixaRepository.findByDiaVencimentoBetweenAndRecorrenteTrue(diaInicio, diaFim)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarPorFaixaValor(BigDecimal valorMinimo, BigDecimal valorMaximo) {
        log.info("Listando contas fixas com valor entre {} e {}", valorMinimo, valorMaximo);
        return contaFixaRepository.findByValorEstimadoBetweenAndRecorrenteTrue(valorMinimo, valorMaximo)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarContasMaiores(BigDecimal valorMinimo) {
        log.info("Listando contas fixas com valor >= {}", valorMinimo);
        return contaFixaRepository.findByValorEstimadoGreaterThanEqualAndRecorrenteTrue(valorMinimo)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ContaFixaResumoDTO obterResumoMensal() {
        log.info("Gerando resumo mensal das contas fixas");

        LocalDate hoje = LocalDate.now();
        String mesAno = hoje.format(DateTimeFormatter.ofPattern("MM/yyyy"));

        List<ContaFixa> contasRecorrentes = contaFixaRepository.findContasRecorrentesOrderByVencimento();
        BigDecimal valorTotal = contaFixaRepository.somarValorEstimadoContasRecorrentes();
        Long quantidadeContas = contaFixaRepository.countByRecorrenteTrue();

        List<ContaFixaResponseDTO> contasDTO = contasRecorrentes.stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());

        return ContaFixaResumoDTO.builder()
                .mesAno(mesAno)
                .quantidadeContasAtivas(quantidadeContas.intValue())
                .valorTotalEstimado(valorTotal != null ? valorTotal : BigDecimal.ZERO)
                .contasVencendoMes(quantidadeContas.intValue())
                .contas(contasDTO)
                .build();
    }

    @Transactional(readOnly = true)
    public List<ContaFixaResponseDTO> listarContasDespesasPorValor() {
        log.info("Listando contas fixas de despesa ordenadas por valor");
        return contaFixaRepository.findContasRecorrentesDespesaOrderByValor()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ContaFixaResponseDTO atualizar(Long id, ContaFixaUpdateDTO updateDTO) {
        log.info("Atualizando conta fixa ID: {}", id);

        ContaFixa contaFixa = contaFixaRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + id));

        // Verificar se o nome foi alterado e se já existe outra conta fixa com o mesmo nome
        if (updateDTO.getNome() != null && !updateDTO.getNome().equals(contaFixa.getNome())) {
            contaFixaRepository.findByNomeIgnoreCase(updateDTO.getNome())
                    .ifPresent(contaFixaExistente -> {
                        if (!contaFixaExistente.getIdContaFixa().equals(id)) {
                            throw new RuntimeException("Já existe uma conta fixa com o nome: " + updateDTO.getNome());
                        }
                    });
            contaFixa.setNome(updateDTO.getNome());
        }

        if (updateDTO.getValorEstimado() != null) {
            contaFixa.setValorEstimado(updateDTO.getValorEstimado());
        }

        if (updateDTO.getDiaVencimento() != null) {
            contaFixa.setDiaVencimento(updateDTO.getDiaVencimento());
        }

        if (updateDTO.getRecorrente() != null) {
            contaFixa.setRecorrente(updateDTO.getRecorrente());
        }

        // Atualizar categoria se fornecida
        if (updateDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(updateDTO.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + updateDTO.getIdCategoria()));
            contaFixa.setCategoria(categoria);
        }

        ContaFixa contaFixaAtualizada = contaFixaRepository.save(contaFixa);
        log.info("Conta fixa atualizada com sucesso");

        return converterParaResponseDTO(contaFixaAtualizada);
    }

    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo conta fixa ID: {}", id);

        ContaFixa contaFixa = contaFixaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + id));

        contaFixaRepository.delete(contaFixa);
        log.info("Conta fixa excluída com sucesso");
    }

    @Transactional
    public ContaFixaResponseDTO alterarRecorrencia(Long id, Boolean recorrente) {
        log.info("Alterando recorrência da conta fixa ID: {} para {}", id, recorrente);

        ContaFixa contaFixa = contaFixaRepository.findByIdWithCategoria(id)
                .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + id));

        contaFixa.setRecorrente(recorrente);
        ContaFixa contaFixaAtualizada = contaFixaRepository.save(contaFixa);
        log.info("Recorrência da conta fixa alterada com sucesso");

        return converterParaResponseDTO(contaFixaAtualizada);
    }

    private ContaFixaResponseDTO converterParaResponseDTO(ContaFixa contaFixa) {
        ContaFixaResponseDTO.CategoriaSimplificadaDTO categoriaDTO = null;

        if (contaFixa.getCategoria() != null) {
            categoriaDTO = ContaFixaResponseDTO.CategoriaSimplificadaDTO.builder()
                    .idCategoria(contaFixa.getCategoria().getIdCategoria())
                    .nome(contaFixa.getCategoria().getNome())
                    .tipo(contaFixa.getCategoria().getTipo().name())
                    .build();
        }

        return ContaFixaResponseDTO.builder()
                .idContaFixa(contaFixa.getIdContaFixa())
                .nome(contaFixa.getNome())
                .valorEstimado(contaFixa.getValorEstimado())
                .diaVencimento(contaFixa.getDiaVencimento())
                .recorrente(contaFixa.getRecorrente())
                .categoria(categoriaDTO)
                .dtInclusao(contaFixa.getDtInclusao())
                .dtAlteracao(contaFixa.getDtAlteracao())
                .build();
    }
}