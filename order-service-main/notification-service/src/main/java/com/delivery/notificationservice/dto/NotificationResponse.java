package com.delivery.notificationservice.dto;

import com.delivery.notificationservice.model.Notification;

import java.time.LocalDateTime;

public class NotificationResponse {

    private final String id;
    private final String canal;
    private final String destinatario;
    private final String assunto;
    private final String conteudo;
    private final String prioridade;
    private final String status;
    private final String resultado;
    private final String referenciaTipo;
    private final String referenciaId;
    private final int tentativas;
    private final LocalDateTime criadaEm;
    private final LocalDateTime enviadaEm;

    private NotificationResponse(Notification n) {
        this.id = n.getId();
        this.canal = n.getCanal().name();
        this.destinatario = n.getDestinatario();
        this.assunto = n.getAssunto();
        this.conteudo = n.getConteudo();
        this.prioridade = n.getPrioridade();
        this.status = n.getStatus().name();
        this.resultado = n.getResultadoEnvio();
        this.referenciaTipo = n.getReferenciaTipo();
        this.referenciaId = n.getReferenciaId();
        this.tentativas = n.getTentativas();
        this.criadaEm = n.getCriadaEm();
        this.enviadaEm = n.getEnviadaEm();
    }

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n);
    }

    public String getId() { return id; }
    public String getCanal() { return canal; }
    public String getDestinatario() { return destinatario; }
    public String getAssunto() { return assunto; }
    public String getConteudo() { return conteudo; }
    public String getPrioridade() { return prioridade; }
    public String getStatus() { return status; }
    public String getResultado() { return resultado; }
    public String getReferenciaTipo() { return referenciaTipo; }
    public String getReferenciaId() { return referenciaId; }
    public int getTentativas() { return tentativas; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getEnviadaEm() { return enviadaEm; }
}
