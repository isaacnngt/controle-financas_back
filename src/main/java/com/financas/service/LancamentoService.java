package com.financas.service;

import com.financas.dto.lancamento.*;
import com.financas.entity.CartaoCredito;
import com.financas.entity.Categoria;
import com.financas.entity.ContaFixa;
import com.financas.entity.Lancamento;
import com.financas.repository.CartaoCreditoRepository;
import com.financas.repository.CategoriaRepository;
import com.financas.repository.ContaFixaRepository;
import com.financas.repository.LancamentoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LancamentoService {

    private final LancamentoRepository lancamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CartaoCreditoRepository cartaoCreditoRepository;
    private final ContaFixaRepository contaFixaRepository;

    // ============= CRUD BÁSICO =============

    @Transactional
    public LancamentoResponseDTO criar(LancamentoCreateDTO createDTO) {
        log.info("Criando novo lançamento: {}", createDTO.getDescricao());

        // Validar categoria
        Categoria categoria = categoriaRepository.findById(createDTO.getIdCategoria())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + createDTO.getIdCategoria()));

        // Validar cartão se fornecido
        CartaoCredito cartaoCredito = null;
        if (createDTO.getIdCartao() != null) {
            cartaoCredito = cartaoCreditoRepository.findById(createDTO.getIdCartao())
                    .orElseThrow(() -> new RuntimeException("Cartão de crédito não encontrado com ID: " + createDTO.getIdCartao()));
        }

        // Validar conta fixa se fornecida
        ContaFixa contaFixa = null;
        if (createDTO.getIdContaFixa() != null) {
            contaFixa = contaFixaRepository.findById(createDTO.getIdContaFixa())
                    .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + createDTO.getIdContaFixa()));
        }

        // Validar valores
        validarValores(createDTO.getValorTotal(), createDTO.getValorPago(), createDTO.getPago());

        Lancamento lancamento = Lancamento.builder()
                .mesAno(createDTO.getMesAno())
                .categoria(categoria)
                .descricao(createDTO.getDescricao())
                .dtLancamento(createDTO.getDtLancamento())
                .dtVencimento(createDTO.getDtVencimento())
                .pago(createDTO.getPago() != null ? createDTO.getPago() : false)
                .valorTotal(createDTO.getValorTotal())
                .valorPago(createDTO.getValorPago() != null ? createDTO.getValorPago() : BigDecimal.ZERO)
                .cartaoCredito(cartaoCredito)
                .contaFixa(contaFixa)
                .build();

        Lancamento lancamentoSalvo = lancamentoRepository.save(lancamento);
        log.info("Lançamento criado com ID: {}", lancamentoSalvo.getIdLancamento());

        return converterParaResponseDTO(lancamentoSalvo);
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> listarTodos() {
        log.info("Listando todos os lançamentos");
        return lancamentoRepository.findAll()
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LancamentoResponseDTO buscarPorId(Long id) {
        log.info("Buscando lançamento por ID: {}", id);
        Lancamento lancamento = lancamentoRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Lançamento não encontrado com ID: " + id));

        return converterParaResponseDTO(lancamento);
    }

    @Transactional
    public LancamentoResponseDTO atualizar(Long id, LancamentoUpdateDTO updateDTO) {
        log.info("Atualizando lançamento ID: {}", id);

        Lancamento lancamento = lancamentoRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Lançamento não encontrado com ID: " + id));

        // Atualizar campos fornecidos
        if (updateDTO.getMesAno() != null) {
            lancamento.setMesAno(updateDTO.getMesAno());
        }

        if (updateDTO.getDescricao() != null) {
            lancamento.setDescricao(updateDTO.getDescricao());
        }

        if (updateDTO.getDtLancamento() != null) {
            lancamento.setDtLancamento(updateDTO.getDtLancamento());
        }

        if (updateDTO.getDtVencimento() != null) {
            lancamento.setDtVencimento(updateDTO.getDtVencimento());
        }

        if (updateDTO.getPago() != null) {
            lancamento.setPago(updateDTO.getPago());
        }

        if (updateDTO.getValorTotal() != null) {
            lancamento.setValorTotal(updateDTO.getValorTotal());
        }

        if (updateDTO.getValorPago() != null) {
            lancamento.setValorPago(updateDTO.getValorPago());
        }

        // Atualizar categoria se fornecida
        if (updateDTO.getIdCategoria() != null) {
            Categoria categoria = categoriaRepository.findById(updateDTO.getIdCategoria())
                    .orElseThrow(() -> new RuntimeException("Categoria não encontrada com ID: " + updateDTO.getIdCategoria()));
            lancamento.setCategoria(categoria);
        }

        // Atualizar cartão se fornecido
        if (updateDTO.getIdCartao() != null) {
            CartaoCredito cartao = cartaoCreditoRepository.findById(updateDTO.getIdCartao())
                    .orElseThrow(() -> new RuntimeException("Cartão não encontrado com ID: " + updateDTO.getIdCartao()));
            lancamento.setCartaoCredito(cartao);
        }

        // Atualizar conta fixa se fornecida
        if (updateDTO.getIdContaFixa() != null) {
            ContaFixa contaFixa = contaFixaRepository.findById(updateDTO.getIdContaFixa())
                    .orElseThrow(() -> new RuntimeException("Conta fixa não encontrada com ID: " + updateDTO.getIdContaFixa()));
            lancamento.setContaFixa(contaFixa);
        }

        // Validar valores atualizados
        validarValores(lancamento.getValorTotal(), lancamento.getValorPago(), lancamento.getPago());

        Lancamento lancamentoAtualizado = lancamentoRepository.save(lancamento);
        log.info("Lançamento atualizado com sucesso");

        return converterParaResponseDTO(lancamentoAtualizado);
    }

    @Transactional
    public void excluir(Long id) {
        log.info("Excluindo lançamento ID: {}", id);

        Lancamento lancamento = lancamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lançamento não encontrado com ID: " + id));

        lancamentoRepository.delete(lancamento);
        log.info("Lançamento excluído com sucesso");
    }

    // ============= ENDPOINTS ESPECIAIS SOLICITADOS =============

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> buscarPorMes(String mesAno) {
        log.info("Buscando lançamentos do mês: {}", mesAno);
        return lancamentoRepository.findByMesAnoWithDetails(mesAno)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BigDecimal calcularDividaTotalMes(String mesAno) {
        log.info("Calculando dívida total do mês: {}", mesAno);
        BigDecimal dividaTotal = lancamentoRepository.calcularDividaTotalMes(mesAno);
        return dividaTotal != null ? dividaTotal : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> listarPagosMes(String mesAno) {
        log.info("Listando lançamentos pagos do mês: {}", mesAno);
        return lancamentoRepository.findPagosByMesAno(mesAno)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    // ============= MÉTODOS COMPLEMENTARES =============

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> listarPendentesMes(String mesAno) {
        log.info("Listando lançamentos pendentes do mês: {}", mesAno);
        return lancamentoRepository.findPendentesByMesAno(mesAno)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResumoMensalDTO obterResumoMensal(String mesAno) {
        log.info("Gerando resumo mensal para: {}", mesAno);

        // Buscar todos os lançamentos do mês
        List<Lancamento> lancamentos = lancamentoRepository.findByMesAnoWithDetails(mesAno);

        // Calcular estatísticas
        Integer totalLancamentos = lancamentos.size();
        Long lancamentosPagos = lancamentoRepository.countByMesAnoAndPago(mesAno, true);
        Long lancamentosPendentes = lancamentoRepository.countByMesAnoAndPago(mesAno, false);

        BigDecimal valorTotal = lancamentoRepository.calcularValorTotalMes(mesAno);
        BigDecimal valorPago = lancamentoRepository.calcularTotalPagoMes(mesAno);
        BigDecimal dividaTotal = lancamentoRepository.calcularDividaTotalMes(mesAno);

        // Calcular percentual pago
        Double percentualPago = 0.0;
        if (valorTotal.compareTo(BigDecimal.ZERO) > 0) {
            percentualPago = valorPago.divide(valorTotal, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
        }

        // Gerar resumo por categoria
        List<Object[]> resumoCategorias = lancamentoRepository.resumoPorCategoriaMes(mesAno);
        List<ResumoMensalDTO.ResumoCategoria> resumoPorCategoria = resumoCategorias.stream()
                .map(this::converterResumoCategoria)
                .collect(Collectors.toList());

        // Converter lançamentos para DTO
        List<LancamentoResponseDTO> lancamentosDTO = lancamentos.stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());

        return ResumoMensalDTO.builder()
                .mesAno(mesAno)
                .totalLancamentos(totalLancamentos)
                .lancamentosPagos(lancamentosPagos.intValue())
                .lancamentosPendentes(lancamentosPendentes.intValue())
                .valorTotal(valorTotal != null ? valorTotal : BigDecimal.ZERO)
                .valorPago(valorPago != null ? valorPago : BigDecimal.ZERO)
                .dividaTotal(dividaTotal != null ? dividaTotal : BigDecimal.ZERO)
                .percentualPago(percentualPago)
                .resumoPorCategoria(resumoPorCategoria)
                .lancamentos(lancamentosDTO)
                .build();
    }

    @Transactional
    public LancamentoResponseDTO marcarComoPago(Long id, BigDecimal valorPago) {
        log.info("Marcando lançamento ID {} como pago com valor: {}", id, valorPago);

        Lancamento lancamento = lancamentoRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Lançamento não encontrado com ID: " + id));

        lancamento.setPago(true);
        lancamento.setValorPago(valorPago != null ? valorPago : lancamento.getValorTotal());

        Lancamento lancamentoAtualizado = lancamentoRepository.save(lancamento);
        log.info("Lançamento marcado como pago");

        return converterParaResponseDTO(lancamentoAtualizado);
    }

    @Transactional(readOnly = true)
    public List<String> listarMesesDisponiveis() {
        log.info("Listando meses/anos disponíveis");
        return lancamentoRepository.findDistinctMesAno();
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> buscarPorDescricao(String descricao) {
        log.info("Buscando lançamentos por descrição: {}", descricao);
        return lancamentoRepository.findByDescricaoContaining(descricao)
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> listarVencendoHoje() {
        log.info("Listando lançamentos que vencem hoje");
        return lancamentoRepository.findVencendoHoje(LocalDate.now())
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LancamentoResponseDTO> listarVencidos() {
        log.info("Listando lançamentos vencidos");
        return lancamentoRepository.findVencidos(LocalDate.now())
                .stream()
                .map(this::converterParaResponseDTO)
                .collect(Collectors.toList());
    }

    // ============= MÉTODOS PRIVADOS =============

    private void validarValores(BigDecimal valorTotal, BigDecimal valorPago, Boolean pago) {
        if (valorPago != null && valorTotal != null && valorPago.compareTo(valorTotal) > 0) {
            throw new RuntimeException("O valor pago não pode ser maior que o valor total");
        }

        if (Boolean.TRUE.equals(pago) && (valorPago == null || valorPago.compareTo(BigDecimal.ZERO) == 0)) {
            log.warn("Lançamento marcado como pago mas sem valor pago informado");
        }
    }

    private ResumoMensalDTO.ResumoCategoria converterResumoCategoria(Object[] dados) {
        return ResumoMensalDTO.ResumoCategoria.builder()
                .nomeCategoria((String) dados[0])
                .tipoCategoria(dados[1].toString())
                .quantidade(((Number) dados[2]).intValue())
                .valorTotal((BigDecimal) dados[3])
                .valorPago((BigDecimal) dados[4])
                .valorPendente((BigDecimal) dados[5])
                .build();
    }

    private LancamentoResponseDTO converterParaResponseDTO(Lancamento lancamento) {
        LancamentoResponseDTO.CategoriaSimplificadaDTO categoriaDTO = null;
        if (lancamento.getCategoria() != null) {
            categoriaDTO = LancamentoResponseDTO.CategoriaSimplificadaDTO.builder()
                    .idCategoria(lancamento.getCategoria().getIdCategoria())
                    .nome(lancamento.getCategoria().getNome())
                    .tipo(lancamento.getCategoria().getTipo().name())
                    .build();
        }

        LancamentoResponseDTO.CartaoSimplificadoDTO cartaoDTO = null;
        if (lancamento.getCartaoCredito() != null) {
            cartaoDTO = LancamentoResponseDTO.CartaoSimplificadoDTO.builder()
                    .idCartao(lancamento.getCartaoCredito().getIdCartao())
                    .nome(lancamento.getCartaoCredito().getNome())
                    .finalCartao(lancamento.getCartaoCredito().getFinalCartao())
                    .bandeira(lancamento.getCartaoCredito().getBandeira() != null ?
                            lancamento.getCartaoCredito().getBandeira().name() : null)
                    .build();
        }

        LancamentoResponseDTO.ContaFixaSimplificadaDTO contaFixaDTO = null;
        if (lancamento.getContaFixa() != null) {
            contaFixaDTO = LancamentoResponseDTO.ContaFixaSimplificadaDTO.builder()
                    .idContaFixa(lancamento.getContaFixa().getIdContaFixa())
                    .nome(lancamento.getContaFixa().getNome())
                    .diaVencimento(lancamento.getContaFixa().getDiaVencimento())
                    .build();
        }

        // Calcular valor pendente
        BigDecimal valorPago = lancamento.getValorPago() != null ? lancamento.getValorPago() : BigDecimal.ZERO;
        BigDecimal valorPendente = lancamento.getValorTotal().subtract(valorPago);

        return LancamentoResponseDTO.builder()
                .idLancamento(lancamento.getIdLancamento())
                .mesAno(lancamento.getMesAno())
                .categoria(categoriaDTO)
                .descricao(lancamento.getDescricao())
                .dtLancamento(lancamento.getDtLancamento())
                .dtVencimento(lancamento.getDtVencimento())
                .pago(lancamento.getPago())
                .valorTotal(lancamento.getValorTotal())
                .valorPago(valorPago)
                .valorPendente(valorPendente)
                .cartaoCredito(cartaoDTO)
                .contaFixa(contaFixaDTO)
                .dtInclusao(lancamento.getDtInclusao())
                .dtAlteracao(lancamento.getDtAlteracao())
                .build();
    }
}