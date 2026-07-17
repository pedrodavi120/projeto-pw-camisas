package ufrn.br.provaPW.dto;

import ufrn.br.provaPW.model.camisetas;
import java.io.Serializable;

public class ItemCarrinho implements Serializable {
    private static final long serialVersionUID = 1L;

    private camisetas camiseta;
    private Integer quantidade;
    private String tamanhoSelecionado;

    public ItemCarrinho() {}

    public ItemCarrinho(camisetas camiseta, Integer quantidade, String tamanhoSelecionado) {
        this.camiseta = camiseta;
        this.quantidade = quantidade;
        this.tamanhoSelecionado = tamanhoSelecionado;
    }

    public camisetas getCamiseta() {
        return camiseta;
    }

    public void setCamiseta(camisetas camiseta) {
        this.camiseta = camiseta;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public String getTamanhoSelecionado() {
        return tamanhoSelecionado;
    }

    public void setTamanhoSelecionado(String tamanhoSelecionado) {
        this.tamanhoSelecionado = tamanhoSelecionado;
    }

    public java.math.BigDecimal getSubtotal() {
        if (camiseta == null || camiseta.getPreco() == null || quantidade == null) {
            return java.math.BigDecimal.ZERO;
        }
        return camiseta.getPreco().multiply(new java.math.BigDecimal(quantidade));
    }
}
