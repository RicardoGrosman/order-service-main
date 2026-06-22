package com.delivery.notificationservice.channel;

public class ResultadoEnvio {

    private final boolean sucesso;
    private final String mensagemFormatada;
    private final String detalhe;

    private ResultadoEnvio(boolean sucesso, String mensagemFormatada, String detalhe) {
        this.sucesso = sucesso;
        this.mensagemFormatada = mensagemFormatada;
        this.detalhe = detalhe;
    }

    public static ResultadoEnvio sucesso(String mensagemFormatada, String detalhe) {
        return new ResultadoEnvio(true, mensagemFormatada, detalhe);
    }

    public static ResultadoEnvio falha(String motivo) {
        return new ResultadoEnvio(false, null, motivo);
    }

    public boolean isSucesso() { return sucesso; }
    public String getMensagemFormatada() { return mensagemFormatada; }
    public String getDetalhe() { return detalhe; }
}
