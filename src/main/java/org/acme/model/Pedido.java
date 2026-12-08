package org.acme.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Pedido extends DefaultEntity {

    @Column(name = "codigo_pedido", nullable = false, unique = true)
    private String codigoPed;

    @Column(name = "qtd_total", nullable = false)
    private Integer qtdTotal;

    @Column(name = "preco_total", nullable = false)
    private BigDecimal precoTotal;

    private Double frete;

    @Column(name = "porcentagem_frete")
    private Integer porcentagemFrete;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "endereco_id", nullable = false)
    private Endereco endereco;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ItemPedido> itens = new ArrayList<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Pagamento> pagamentos = new ArrayList<>();

    public String getCodigoPed() {
        return codigoPed;
    }

    public void setCodigoPed(String codigoPed) {
        this.codigoPed = codigoPed;
    }

    public Integer getQtdTotal() {
        return qtdTotal;
    }

    public void setQtdTotal(Integer qtdTotal) {
        this.qtdTotal = qtdTotal;
    }

    public BigDecimal getPrecoTotal() {
        return precoTotal;
    }

    public void setPrecoTotal(BigDecimal precoTotal) {
        this.precoTotal = precoTotal;
    }

    public Double getFrete() {
        return frete;
    }

    public void setFrete(Double frete) {
        this.frete = frete;
    }

    public Integer getPorcentagemFrete() {
        return porcentagemFrete;
    }

    public void setPorcentagemFrete(Integer porcentagemFrete) {
        this.porcentagemFrete = porcentagemFrete;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public List<Pagamento> getPagamentos() {
        return pagamentos;
    }

    public void setPagamentos(List<Pagamento> pagamentos) {
        this.pagamentos = pagamentos;
    }

    public void adicionarItem(ItemPedido item) {
        if (item == null || itens.contains(item)) {
            return;
        }
        item.setPedido(this);
        itens.add(item);
    }

    public void removerItem(ItemPedido item) {
        if (itens.remove(item)) {
            item.setPedido(null);
        }
    }

    public void adicionarPagamento(Pagamento pagamento) {
        if (pagamento == null || pagamentos.contains(pagamento)) {
            return;
        }
        pagamento.setPedido(this);
        pagamentos.add(pagamento);
    }

    public void removerPagamento(Pagamento pagamento) {
        if (pagamentos.remove(pagamento)) {
            pagamento.setPedido(null);
        }
    }

    public boolean possuiPagamentoAprovado() {
        return pagamentos.stream()
                .anyMatch(pagamento -> pagamento.getStatusPg() == StatusPagamento.APROVADO);
    }

    public void recalcularTotais() {
        int quantidade = itens.stream()
                .map(ItemPedido::getQuantidade)
                .filter(java.util.Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        BigDecimal subtotal = itens.stream()
                .map(ItemPedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal freteCalculado;
        if (porcentagemFrete != null) {
            freteCalculado = subtotal
                    .multiply(BigDecimal.valueOf(porcentagemFrete))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            this.frete = freteCalculado.doubleValue();
        } else if (frete != null) {
            freteCalculado = BigDecimal.valueOf(frete);
        } else {
            freteCalculado = BigDecimal.ZERO;
        }

        this.qtdTotal = quantidade;
        this.precoTotal = subtotal.add(freteCalculado).setScale(2, RoundingMode.HALF_UP);
    }
}
