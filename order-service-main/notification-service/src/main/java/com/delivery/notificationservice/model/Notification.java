package com.delivery.notificationservice.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Notification {

    private final String id;
    private final NotificationChannel canal;
    private final String destinatario;
    private final String assunto;
    private final String conteudo;
    private final String prioridade;
    private final String referenciaTipo;
    private final String referenciaId;
    private final LocalDateTime criadaEm;
    private NotificationStatus status;
    private LocalDateTime enviadaEm;
    private String resultadoEnvio;
    private int tentativas;

    private Notification(Builder builder) {
        this.id = "NOTIF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.canal = builder.canal;
        this.destinatario = builder.destinatario;
        this.assunto = builder.assunto;
        this.conteudo = builder.conteudo;
        this.prioridade = builder.prioridade != null ? builder.prioridade : "NORMAL";
        this.referenciaTipo = builder.referenciaTipo;
        this.referenciaId = builder.referenciaId;
        this.status = NotificationStatus.PENDENTE;
        this.criadaEm = LocalDateTime.now();
        this.tentativas = 0;
    }

    public static Builder builder() {
        return new Builder();
    }

    public void registrarTentativa() {
        this.tentativas++;
    }

    public void marcarEnviada(String resultado) {
        this.status = NotificationStatus.ENVIADA;
        this.enviadaEm = LocalDateTime.now();
        this.resultadoEnvio = resultado;
    }

    public void marcarFalha(String motivo) {
        this.status = NotificationStatus.FALHOU;
        this.resultadoEnvio = motivo;
    }

    public String getId() { return id; }
    public NotificationChannel getCanal() { return canal; }
    public String getDestinatario() { return destinatario; }
    public String getAssunto() { return assunto; }
    public String getConteudo() { return conteudo; }
    public String getPrioridade() { return prioridade; }
    public String getReferenciaTipo() { return referenciaTipo; }
    public String getReferenciaId() { return referenciaId; }
    public NotificationStatus getStatus() { return status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getEnviadaEm() { return enviadaEm; }
    public String getResultadoEnvio() { return resultadoEnvio; }
    public int getTentativas() { return tentativas; }

    public static class Builder {
        private NotificationChannel canal;
        private String destinatario;
        private String assunto;
        private String conteudo;
        private String prioridade;
        private String referenciaTipo;
        private String referenciaId;

        public Builder canal(NotificationChannel canal) {
            this.canal = canal;
            return this;
        }

        public Builder destinatario(String destinatario) {
            this.destinatario = destinatario;
            return this;
        }

        public Builder assunto(String assunto) {
            this.assunto = assunto;
            return this;
        }

        public Builder conteudo(String conteudo) {
            this.conteudo = conteudo;
            return this;
        }

        public Builder prioridade(String prioridade) {
            this.prioridade = prioridade;
            return this;
        }

        public Builder referencia(String tipo, String id) {
            this.referenciaTipo = tipo;
            this.referenciaId = id;
            return this;
        }

        public Notification build() {
            if (canal == null) {
                throw new IllegalArgumentException("Canal da notificação é obrigatório");
            }
            return new Notification(this);
        }
    }
}
