package br.com.pedroaragoni.inventario.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.email.remetente}")
    private String remetente;

    public EmailService(JavaMailSender mailSender,
                        TemplateEngine templateEngine) {

        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    // Envia o e-mail em HTML e texto simples.
    private void enviarEmail(String destinatario,
                             String assunto,
                             String texto,
                             String html) {

        mailSender.send(mensagem -> {

            MimeMessageHelper email = new MimeMessageHelper(
                    mensagem,
                    true,
                    StandardCharsets.UTF_8.name()
            );

            email.setFrom(remetente);
            email.setTo(destinatario);
            email.setSubject(assunto);
            email.setText(texto, html);
        });
    }

    // Envia o e-mail de recuperação de senha.
    public void enviarRecuperacaoSenha(
            String destinatario,
            String nome,
            String link) {

        String assunto =
                "Recuperação de senha — Inventário Escolar";

        Context contexto = new Context();

        contexto.setVariable("nome", nome);
        contexto.setVariable("link", link);

        String html = templateEngine.process(
                "emails/recuperacao", contexto);

        String texto = """
                Olá, %s!

                Recebemos uma solicitação para redefinir
                a senha da sua conta.

                Acesse o link abaixo:

                %s

                O link é válido por 30 minutos e pode
                ser utilizado apenas uma vez.

                Caso não tenha solicitado esta alteração,
                ignore este e-mail.

                Inventário Escolar
                """.formatted(nome, link);

        enviarEmail(destinatario, assunto, texto, html);
    }

    // Envia o convite para um funcionário.
    public void enviarConvite(
            String destinatario,
            String escola,
            String link) {

        String assunto =
                "Você foi convidado para o Inventário Escolar";

        Context contexto = new Context();

        contexto.setVariable("escola", escola);
        contexto.setVariable("link", link);

        String html = templateEngine.process(
                "emails/convite", contexto);

        String texto = """
                Olá!

                Você foi convidado para participar
                do Inventário Escolar da escola %s.

                Acesse o link abaixo para criar sua conta:

                %s

                Este convite é válido por 48 horas e pode
                ser utilizado apenas uma vez.

                Caso não reconheça este convite,
                ignore esta mensagem.

                Inventário Escolar
                """.formatted(escola, link);

        enviarEmail(destinatario, assunto, texto, html);
    }
}