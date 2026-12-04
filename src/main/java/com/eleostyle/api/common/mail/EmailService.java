package com.eleostyle.api.common.mail;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@eleostyle.com}")
    private String mailFrom;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    public EmailService(org.springframework.beans.factory.ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    /**
     * Envía un correo electrónico asíncrono notificando el cambio o actualización
     * en el pedido.
     */
    @Async
    public void enviarActualizacionPedidoAsync(
            String destinatarioEmail,
            String clienteNombre,
            String codigoPedido,
            String estadoAnterior,
            String estadoNuevo,
            String descripcionPrenda,
            String fechaEstimadaEntrega,
            String notas) {
        if (!mailEnabled) {
            log.info(
                    "Envío de correos deshabilitado en configuración (app.mail.enabled=false). Omitiendo correo para {}",
                    destinatarioEmail);
            return;
        }

        if (destinatarioEmail == null || destinatarioEmail.trim().isEmpty() || !destinatarioEmail.contains("@")) {
            log.warn("No se pudo enviar correo para el pedido {}: cliente no tiene un email válido registrado ({})",
                    codigoPedido, destinatarioEmail);
            return;
        }

        if (mailSender == null) {
            log.warn(
                    "JavaMailSender no está disponible o no se encuentra configurado el servidor SMTP. Simulación de envío exitosa para {}",
                    destinatarioEmail);
            return;
        }

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

            helper.setFrom(mailFrom, "Eleo Style - Atelier & Sastrería");
            helper.setTo(destinatarioEmail.trim());
            helper.setSubject("Actualización de tu Pedido " + codigoPedido + " - Eleo Style");

            String htmlBody = construirPlantillaHtml(clienteNombre, codigoPedido, estadoAnterior, estadoNuevo,
                    descripcionPrenda, fechaEstimadaEntrega, notas);
            helper.setText(htmlBody, true);

            mailSender.send(mimeMessage);
            log.info("Correo de notificación de pedido {} enviado exitosamente a {}", codigoPedido, destinatarioEmail);
        } catch (Exception e) {
            log.error("Error al enviar correo electrónico de notificación para el pedido {} a {}: {}", codigoPedido,
                    destinatarioEmail, e.getMessage());
        }
    }

    private String construirPlantillaHtml(
            String clienteNombre,
            String codigoPedido,
            String estadoAnterior,
            String estadoNuevo,
            String descripcionPrenda,
            String fechaEstimadaEntrega,
            String notas) {
        String mensajeEstado;
        String colorEstado;

        if ("LISTO_PARA_ENTREGAR".equalsIgnoreCase(estadoNuevo)
                || "Listo para entregar".equalsIgnoreCase(estadoNuevo)) {
            mensajeEstado = "¡Buenas noticias! Tu prenda ha finalizado su proceso de confección y ya se encuentra <strong>lista para entregar</strong> en nuestro atelier.";
            colorEstado = "#10b981"; // esmeralda
        } else if ("ENTREGADO".equalsIgnoreCase(estadoNuevo) || "Entregado".equalsIgnoreCase(estadoNuevo)) {
            mensajeEstado = "Tu pedido ha sido marcado como <strong>entregado</strong>. Agradecemos tu confianza en nuestra sastrería y esperamos que disfrutes tu prenda hecha a medida.";
            colorEstado = "#3b82f6"; // azul
        } else {
            mensajeEstado = "Tu pedido se encuentra actualmente <strong>en proceso</strong> de confección y diseño por parte de nuestros sastres y modistas.";
            colorEstado = "#f59e0b"; // ambar
        }

        String safeNombre = clienteNombre != null ? clienteNombre : "Estimado(a) Cliente";
        String safeDescripcion = descripcionPrenda != null ? descripcionPrenda : "Prenda a medida";
        String safeFecha = fechaEstimadaEntrega != null ? fechaEstimadaEntrega : "Por confirmar";
        String safeNotas = (notas != null && !notas.isBlank()) ? notas : "Sin observaciones adicionales.";

        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                            background-color: #0b0f17;
                            color: #f1f5f9;
                            margin: 0;
                            padding: 24px;
                        }
                        .container {
                            max-width: 600px;
                            margin: 0 auto;
                            background: #111827;
                            border-radius: 16px;
                            border: 1px solid #1f2937;
                            overflow: hidden;
                            box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.5);
                        }
                        .header {
                            background: linear-gradient(135deg, #1e1b4b 0%%, #0f172a 100%%);
                            border-bottom: 2px solid #d97706;
                            padding: 32px 24px;
                            text-align: center;
                        }
                        .brand-title {
                            font-size: 24px;
                            font-weight: 800;
                            letter-spacing: 2px;
                            color: #ffffff;
                            margin: 0;
                        }
                        .brand-gold {
                            color: #fbbf24;
                        }
                        .brand-subtitle {
                            font-size: 11px;
                            color: #fbbf24;
                            text-transform: uppercase;
                            letter-spacing: 3px;
                            margin-top: 6px;
                        }
                        .content {
                            padding: 32px 24px;
                        }
                        .greeting {
                            font-size: 18px;
                            font-weight: 600;
                            color: #f8fafc;
                            margin-bottom: 12px;
                        }
                        .status-box {
                            background-color: #1e293b;
                            border-left: 4px solid %s;
                            border-radius: 8px;
                            padding: 16px;
                            margin: 20px 0;
                            font-size: 14px;
                            line-height: 1.5;
                            color: #cbd5e1;
                        }
                        .details-card {
                            background-color: #0f172a;
                            border: 1px solid #334155;
                            border-radius: 12px;
                            padding: 20px;
                            margin-top: 24px;
                        }
                        .details-title {
                            font-size: 13px;
                            text-transform: uppercase;
                            letter-spacing: 1.5px;
                            color: #94a3b8;
                            margin-top: 0;
                            margin-bottom: 16px;
                            border-bottom: 1px solid #1e293b;
                            padding-bottom: 8px;
                        }
                        .detail-row {
                            display: flex;
                            justify-content: space-between;
                            padding: 8px 0;
                            border-bottom: 1px dashed #1e293b;
                            font-size: 13px;
                        }
                        .detail-row:last-child {
                            border-bottom: none;
                        }
                        .detail-label {
                            color: #94a3b8;
                        }
                        .detail-value {
                            color: #f1f5f9;
                            font-weight: 600;
                            text-align: right;
                        }
                        .badge {
                            display: inline-block;
                            padding: 4px 10px;
                            border-radius: 9999px;
                            font-size: 12px;
                            font-weight: 700;
                            background: %s;
                            color: #0f172a;
                        }
                        .footer {
                            background-color: #090d16;
                            border-top: 1px solid #1e293b;
                            padding: 20px 24px;
                            text-align: center;
                            font-size: 11px;
                            color: #64748b;
                            line-height: 1.6;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1 class="brand-title">ELEO <span class="brand-gold">STYLE</span></h1>
                            <div class="brand-subtitle">Atelier & Sastrería de Alta Costura</div>
                        </div>
                        <div class="content">
                            <div class="greeting">Estimado(a) %s,</div>
                            <p style="font-size: 14px; color: #94a3b8; margin: 0 0 16px 0;">
                                Te informamos que tu pedido ha tenido una actualización importante de estado.
                            </p>

                            <div class="status-box">
                                %s
                            </div>

                            <div class="details-card">
                                <h2 class="details-title">Detalles del Pedido</h2>
                                <div class="detail-row">
                                    <span class="detail-label">Código:</span>
                                    <span class="detail-value" style="color: #fbbf24; font-family: monospace;">%s</span>
                                </div>
                                <div class="detail-row">
                                    <span class="detail-label">Estado Actual:</span>
                                    <span class="badge">%s</span>
                                </div>
                                <div class="detail-row">
                                    <span class="detail-label">Prenda / Trabajo:</span>
                                    <span class="detail-value">%s</span>
                                </div>
                                <div class="detail-row">
                                    <span class="detail-label">Entrega Estimada:</span>
                                    <span class="detail-value">%s</span>
                                </div>
                                <div class="detail-row">
                                    <span class="detail-label">Observaciones:</span>
                                    <span class="detail-value" style="font-weight: normal; font-size: 12px;">%s</span>
                                </div>
                            </div>

                            <p style="font-size: 13px; color: #94a3b8; margin-top: 24px; text-align: center;">
                                Puedes consultar el avance de tus prendas y pedidos en cualquier momento ingresando tu número de celular o correo en nuestro portal web.
                            </p>
                        </div>
                        <div class="footer">
                            Este es un mensaje automático generado por el sistema de <strong>Eleo Style</strong>.<br>
                            Si tienes alguna duda o solicitud especial, contáctanos directamente en nuestro taller.
                        </div>
                    </div>
                </body>
                </html>
                """
                .formatted(
                        colorEstado,
                        colorEstado,
                        safeNombre,
                        mensajeEstado,
                        codigoPedido,
                        estadoNuevo,
                        safeDescripcion,
                        safeFecha,
                        safeNotas);
    }
}
