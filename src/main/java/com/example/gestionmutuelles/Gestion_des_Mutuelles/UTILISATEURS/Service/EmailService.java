package com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from}")
    private String emailFrom;

    @Value("${app.base-url:https://dgps-api.mzeba.dev}")
    private String apiBaseUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Déterminer l'URL de connexion en fonction du rôle
     */
    private String determinerUrlConnexion(String role) {
        if (role == null) {
            return "https://dgps.teeritech.bf";
        }

        switch (role) {
            case "SUPER_ADMIN":
            case "ADMIN_DGPS":
                return "https://dgps.teeritech.bf/admin/";
            case "GESTIONNAIRE_MUTUELLE":
                return "https://dgps.teeritech.bf/mutuelle/";
            case "AGENT_CENTRE":
                return "https://dgps.teeritech.bf/sante/";
            case "VALIDATEUR_AGREMENT":
            case "SECRETARIAT_COTEMS":
            case "UTILISATEUR_COTEMS":
                return "https://dgps.teeritech.bf/agrementation";
            default:
                return "https://dgps.teeritech.bf";
        }
    }

    /**
     * Envoyer un email de bienvenue avec les identifiants de connexion
     * 
     * @Async permet d'exécuter cette méthode en arrière-plan sans bloquer la
     *        réponse HTTP
     */
    @Async
    public void envoyerEmailBienvenue(String destinataire, String nom, String prenom, String username,
            String motDePasse, String role) {
        System.out.println("📧 ENVOI EMAIL - Début de traitement");
        System.out.println("   Destinataire: " + destinataire);
        System.out.println("   Rôle: " + role);
        System.out.println("   Nom: " + nom + " " + prenom);

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("🎉 Bienvenue sur la Plateforme Nationale des Mutuelles Sociales");
            helper.setBcc(emailFrom); // Ajouter une copie cachée à l'adresse d'envoi pour suivi interne

            String urlConnexion = determinerUrlConnexion(role);

            String contenuHtml = String.format(
                    "<!DOCTYPE html>" +
                            "<html>" +
                            "<head>" +
                            "    <meta charset='UTF-8'>" +
                            "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                            "</head>" +
                            "<body style='margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7fa;'>"
                            +
                            "    <table width='100%%' cellpadding='0' cellspacing='0' style='background-color: #f4f4f4; padding: 20px;'>"
                            +
                            "        <tr>" +
                            "            <td align='center'>" +
                            "                <table width='600' cellpadding='0' cellspacing='0' style='background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>"
                            +
                            "                    <!-- Header -->" +
                            "                    <tr>" +
                            "                        <td style='background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 40px 30px; text-align: center;'>"
                            +
                            "                            <h1 style='color: #ffffff; margin: 0; font-size: 28px; font-weight: bold;'>Bienvenue !</h1>"
                            +
                            "                            <p style='color: #f0f0f0; margin: 10px 0 0 0; font-size: 16px;'>Plateforme Nationale des Mutuelles Sociales</p>"
                            +
                            "                        </td>" +
                            "                    </tr>" +
                            "                    <!-- Content -->" +
                            "                    <tr>" +
                            "                        <td style='padding: 40px 30px;'>" +
                            "                            <p style='color: #333333; font-size: 16px; line-height: 24px; margin: 0 0 20px 0;'>"
                            +
                            "                                Bonjour <strong>%s %s</strong>,</p>" +
                            "                            <p style='color: #555555; font-size: 15px; line-height: 24px; margin: 0 0 30px 0;'>"
                            +
                            "                                Votre compte a été créé avec succès ! Vous pouvez dès maintenant accéder à la plateforme avec vos identifiants ci-dessous :"
                            +
                            "                            </p>" +
                            "                            <!-- Credentials Box -->" +
                            "                            <table width='100%%' cellpadding='0' cellspacing='0' style='background-color: #f8f9fa; border-radius: 6px; border-left: 4px solid #667eea; margin: 0 0 30px 0;'>"
                            +
                            "                                <tr>" +
                            "                                    <td style='padding: 20px;'>" +
                            "                                        <table width='100%%' cellpadding='8' cellspacing='0'>"
                            +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; width: 40%%;'><strong>👤 Nom d'utilisateur</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px;'><strong>%s</strong></td>"
                            +
                            "                                            </tr>" +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; padding-top: 12px;'><strong>📧 Email</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px; padding-top: 12px;'>%s</td>"
                            +
                            "                                            </tr>" +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; padding-top: 12px;'><strong>🔑 Mot de passe</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px; font-family: monospace; background-color: #ffffff; padding: 8px 12px; border-radius: 4px; margin-top: 12px; display: inline-block;'><strong>%s</strong></td>"
                            +
                            "                                            </tr>" +
                            "                                        </table>" +
                            "                                    </td>" +
                            "                                </tr>" +
                            "                            </table>" +
                            "                            <!-- Security Notice -->" +
                            "                            <div style='background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 0 0 30px 0; border-radius: 4px;'>"
                            +
                            "                                <p style='color: #856404; font-size: 14px; margin: 0; line-height: 20px;'>"
                            +
                            "                                    <strong>🔒 Sécurité :</strong> Pour protéger votre compte, nous vous recommandons vivement de modifier ce mot de passe temporaire lors de votre première connexion."
                            +
                            "                                </p>" +
                            "                            </div>" +
                            "                            <!-- CTA Button -->" +
                            "                            <div style='text-align: center; margin: 30px 0;'>" +
                            "                                <a href='%s' style='background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: #ffffff; padding: 14px 40px; text-decoration: none; border-radius: 25px; font-size: 16px; font-weight: bold; display: inline-block; box-shadow: 0 4px 6px rgba(102, 126, 234, 0.3);'>🚀 Se connecter maintenant</a>"
                            +
                            "                            </div>" +
                            "                            <p style='color: #9CA3AF; font-size: 13px; text-align: center; margin: 20px 0 0 0; line-height: 20px;'>"
                            +
                            "                                Si le bouton ne fonctionne pas, copiez ce lien :<br>" +
                            "                                <a href='%s' style='color: #667eea; text-decoration: none; font-weight: 600;'>%s</a>"
                            +
                            "                            </p>" +
                            "                        </td>" +
                            "                    </tr>" +
                            "                    <!-- Footer -->" +
                            "                    <tr>" +
                            "                        <td style='background-color: #f8f9fa; padding: 25px 30px; text-align: center; border-top: 1px solid #e9ecef;'>"
                            +
                            "                            <p style='color: #6c757d; font-size: 13px; margin: 0 0 10px 0;'>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>"
                            +
                            "                            <p style='color: #6c757d; font-size: 13px; margin: 0;'>© 2026 Plateforme Nationale des Mutuelles Sociales. Tous droits réservés.</p>"
                            +
                            "                        </td>" +
                            "                    </tr>" +
                            "                </table>" +
                            "            </td>" +
                            "        </tr>" +
                            "    </table>" +
                            "</body>" +
                            "</html>",
                    prenom, nom, username, destinataire, motDePasse, urlConnexion, urlConnexion, urlConnexion);

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);
            System.out.println("✅ EMAIL ENVOYÉ AVEC SUCCÈS à " + destinataire + " (Rôle: " + role + ")");

        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email à " + destinataire + ": " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envoyer un email de réinitialisation de mot de passe
     * 
     * @Async permet d'exécuter cette méthode en arrière-plan sans bloquer la
     *        réponse HTTP
     */
    @Async
    public void envoyerEmailResetPassword(String destinataire, String nom, String prenom, String username,
            String nouveauMotDePasse, String role) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("🔑 Réinitialisation de votre mot de passe");

            String urlConnexion = determinerUrlConnexion(role);

            String contenuHtml = String.format(
                    "<!DOCTYPE html>" +
                            "<html>" +
                            "<head>" +
                            "    <meta charset='UTF-8'>" +
                            "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                            "</head>" +
                            "<body style='margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7fa;'>"
                            +
                            "    <table width='100%%' cellpadding='0' cellspacing='0' style='background-color: #f4f4f4; padding: 20px;'>"
                            +
                            "        <tr>" +
                            "            <td align='center'>" +
                            "                <table width='600' cellpadding='0' cellspacing='0' style='background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>"
                            +
                            "                    <!-- Header -->" +
                            "                    <tr>" +
                            "                        <td style='background: linear-gradient(135deg, #f093fb 0%%, #f5576c 100%%); padding: 40px 30px; text-align: center;'>"
                            +
                            "                            <h1 style='color: #ffffff; margin: 0; font-size: 28px; font-weight: bold;'>Réinitialisation de mot de passe</h1>"
                            +
                            "                            <p style='color: #f0f0f0; margin: 10px 0 0 0; font-size: 16px;'>Plateforme Nationale des Mutuelles Sociales</p>"
                            +
                            "                        </td>" +
                            "                    </tr>" +
                            "                    <!-- Content -->" +
                            "                    <tr>" +
                            "                        <td style='padding: 40px 30px;'>" +
                            "                            <p style='color: #333333; font-size: 16px; line-height: 24px; margin: 0 0 20px 0;'>"
                            +
                            "                                Bonjour <strong>%s %s</strong>,</p>" +
                            "                            <p style='color: #555555; font-size: 15px; line-height: 24px; margin: 0 0 30px 0;'>"
                            +
                            "                                Votre mot de passe a été réinitialisé avec succès. Voici vos nouveaux identifiants de connexion :"
                            +
                            "                            </p>" +
                            "                            <!-- Credentials Box -->" +
                            "                            <table width='100%%' cellpadding='0' cellspacing='0' style='background-color: #f8f9fa; border-radius: 6px; border-left: 4px solid #f5576c; margin: 0 0 30px 0;'>"
                            +
                            "                                <tr>" +
                            "                                    <td style='padding: 20px;'>" +
                            "                                        <table width='100%%' cellpadding='8' cellspacing='0'>"
                            +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; width: 40%%;'><strong>👤 Nom d'utilisateur</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px;'><strong>%s</strong></td>"
                            +
                            "                                            </tr>" +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; padding-top: 12px;'><strong>📧 Email</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px; padding-top: 12px;'>%s</td>"
                            +
                            "                                            </tr>" +
                            "                                            <tr>" +
                            "                                                <td style='color: #666666; font-size: 14px; padding-top: 12px;'><strong>🔑 Nouveau mot de passe</strong></td>"
                            +
                            "                                                <td style='color: #333333; font-size: 14px; font-family: monospace; background-color: #ffffff; padding: 8px 12px; border-radius: 4px; margin-top: 12px; display: inline-block;'><strong>%s</strong></td>"
                            +
                            "                                            </tr>" +
                            "                                        </table>" +
                            "                                    </td>" +
                            "                                </tr>" +
                            "                            </table>" +
                            "                            <!-- Security Notice -->" +
                            "                            <div style='background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 0 0 30px 0; border-radius: 4px;'>"
                            +
                            "                                <p style='color: #856404; font-size: 14px; margin: 0; line-height: 20px;'>"
                            +
                            "                                    <strong>🔒 Sécurité :</strong> Pour protéger votre compte, nous vous recommandons vivement de modifier ce mot de passe lors de votre prochaine connexion."
                            +
                            "                                </p>" +
                            "                            </div>" +
                            "                            <!-- CTA Button -->" +
                            "                            <div style='text-align: center; margin: 30px 0;'>" +
                            "                                <a href='%s' style='background: linear-gradient(135deg, #f093fb 0%%, #f5576c 100%%); color: #ffffff; padding: 14px 40px; text-decoration: none; border-radius: 25px; font-size: 16px; font-weight: bold; display: inline-block; box-shadow: 0 4px 6px rgba(245, 87, 108, 0.3);'>🚀 Se connecter</a>"
                            +
                            "                            </div>" +
                            "                            <p style='color: #9CA3AF; font-size: 13px; text-align: center; margin: 20px 0 0 0; line-height: 20px;'>"
                            +
                            "                                Si le bouton ne fonctionne pas, copiez ce lien :<br>" +
                            "                                <a href='%s' style='color: #f5576c; text-decoration: none; font-weight: 600;'>%s</a>"
                            +
                            "                            </p>" +
                            "                        </td>" +
                            "                    </tr>" +
                            "                    <!-- Footer -->" +
                            "                    <tr>" +
                            "                        <td style='background-color: #f8f9fa; padding: 25px 30px; text-align: center; border-top: 1px solid #e9ecef;'>"
                            +
                            "                            <p style='color: #6c757d; font-size: 13px; margin: 0 0 10px 0;'>Cet email a été envoyé automatiquement, merci de ne pas y répondre.</p>"
                            +
                            "                            <p style='color: #6c757d; font-size: 13px; margin: 0;'>© 2026 Plateforme Nationale des Mutuelles Sociales. Tous droits réservés.</p>"
                            +
                            "                        </td>" +
                            "                    </tr>" +
                            "                </table>" +
                            "            </td>" +
                            "        </tr>" +
                            "    </table>" +
                            "</body>" +
                            "</html>",
                    prenom, nom, username, destinataire, nouveauMotDePasse, urlConnexion, urlConnexion, urlConnexion);

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);

            System.out.println("✅ Email de réinitialisation de mot de passe envoyé à " + destinataire);

        } catch (MessagingException e) {
            System.err
                    .println("❌ Erreur d'envoi d'email de réinitialisation à " + destinataire + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'envoi de l'email de réinitialisation: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Erreur technique lors de l'envoi de l'email: " + e.getMessage());
        }
    }

    /**
     * Envoyer un email générique
     * 
     * @Async permet d'exécuter cette méthode en arrière-plan sans bloquer la
     *        réponse HTTP
     */
    @Async
    public void envoyerEmail(String destinataire, String sujet, String contenu) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(contenu, false);

            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ============ EMAILS POUR DEMANDES D'AGRÉMENT ============

    /**
     * Envoyer un email de confirmation de soumission de demande d'agrément
     */
    @Async
    public void envoyerEmailConfirmationDemande(String destinataire, String nomMutuelle, String codeDemande) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("✅ Confirmation de réception de votre demande d'agrément - " + codeDemande);

            String contenuHtml = String.format(
                    "<html>" +
                            "<body style='font-family: Arial, sans-serif; padding: 20px;'>" +
                            "<div style='max-width: 600px; margin: 0 auto; border: 1px solid #ddd; border-radius: 8px; padding: 20px;'>"
                            +
                            "<h2 style='color: #2c5f2d; text-align: center;'>✅ Demande d'agrément reçue</h2>" +
                            "<p>Bonjour,</p>" +
                            "<p>Nous avons bien reçu votre demande d'agrément pour la mutuelle <strong>%s</strong>.</p>"
                            +
                            "<div style='background-color: #f5f5f5; padding: 15px; border-radius: 5px; margin: 20px 0;'>"
                            +
                            "<p><strong>Numéro de demande :</strong> %s</p>" +
                            "<p><strong>Mutuelle :</strong> %s</p>" +
                            "<p><strong>Statut :</strong> En attente d'examen</p>" +
                            "</div>" +
                            "<p>Votre demande sera examinée par nos services dans les meilleurs délais. Vous recevrez une notification par email une fois le traitement effectué.</p>"
                            +
                            "</div>" +
                            "</body>" +
                            "</html>",
                    nomMutuelle, codeDemande, nomMutuelle);

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);

            System.out.println("✅ Email de confirmation de demande envoyé à " + destinataire);

        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email de confirmation : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envoyer un email d'approbation d'agrément
     */
    @Async
    public void envoyerEmailApprobationAgrement(String destinataire, String nomMutuelle, String codeDemande,
            String mutuelleId) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("🎉 Votre demande d'agrément a été approuvée - " + codeDemande);

            String contenuHtml = String.format(
                    "<html>" +
                            "<body style='font-family: Arial, sans-serif; padding: 20px;'>" +
                            "<div style='max-width: 600px; margin: 0 auto; border: 1px solid #ddd; border-radius: 8px; padding: 20px;'>"
                            +
                            "<h2 style='color: #2c5f2d; text-align: center;'>🎉 Félicitations ! Agrément accordé</h2>"
                            +
                            "<p>Bonjour,</p>" +
                            "<p>Nous avons le plaisir de vous informer que votre demande d'agrément pour la mutuelle <strong>%s</strong> a été approuvée.</p>"
                            +
                            "<div style='background-color: #e8f5e9; padding: 15px; border-radius: 5px; border-left: 4px solid #2c5f2d; margin: 20px 0;'>"
                            +
                            "<p><strong>Numéro de demande :</strong> %s</p>" +
                            "<p><strong>Mutuelle :</strong> %s</p>" +
                            "<p><strong>Statut :</strong> ✅ AGRÉÉE</p>" +
                            "<p><strong>ID Mutuelle :</strong> %s</p>" +
                            "</div>" +
                            "<p>Votre mutuelle est désormais officiellement agréée et enregistrée dans le système national de gestion des mutuelles sociales.</p>"
                            +
                            "<p><strong>Prochaines étapes :</strong></p>" +
                            "<ol>" +
                            "<li>Vous pouvez maintenant accéder au portail de gestion de votre mutuelle</li>" +
                            "<li>Créez vos comptes utilisateurs pour les gestionnaires</li>" +
                            "<li>Configurez les paramètres de votre mutuelle</li>" +
                            "<li>Commencez à enregistrer vos adhérents</li>" +
                            "</ol>" +
                            "<p style='margin-top: 30px;'>Cordialement,</p>" +
                            "<p><strong>Direction Générale de la Protection Sociale</strong></p>" +
                            "</div>" +
                            "</body>" +
                            "</html>",
                    nomMutuelle, codeDemande, nomMutuelle, mutuelleId);

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);

            System.out.println("✅ Email d'approbation d'agrément envoyé à " + destinataire);

        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email d'approbation : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envoyer un email de rejet de demande d'agrément
     */
    @Async
    public void envoyerEmailRejetAgrement(String destinataire, String nomMutuelle, String codeDemande,
            String motifRejet) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("❌ Décision concernant votre demande d'agrément - " + codeDemande);

            String contenuHtml = String.format(
                    "<html>" +
                            "<body style='font-family: Arial, sans-serif; padding: 20px;'>" +
                            "<div style='max-width: 600px; margin: 0 auto; border: 1px solid #ddd; border-radius: 8px; padding: 20px;'>"
                            +
                            "<h2 style='color: #c62828; text-align: center;'>Décision concernant votre demande d'agrément</h2>"
                            +
                            "<p>Bonjour,</p>" +
                            "<p>Nous accusons réception de votre demande d'agrément pour la mutuelle <strong>%s</strong>.</p>"
                            +
                            "<p>Après examen de votre dossier, nous sommes au regret de vous informer que votre demande ne peut être approuvée pour le moment.</p>"
                            +
                            "<div style='background-color: #ffebee; padding: 15px; border-radius: 5px; border-left: 4px solid #c62828; margin: 20px 0;'>"
                            +
                            "<p><strong>Numéro de demande :</strong> %s</p>" +
                            "<p><strong>Mutuelle :</strong> %s</p>" +
                            "<p><strong>Statut :</strong> ❌ NON APPROUVÉE</p>" +
                            "<p><strong>Motif :</strong></p>" +
                            "<p style='white-space: pre-wrap;'>%s</p>" +
                            "</div>" +
                            "<p>Vous pouvez soumettre une nouvelle demande après avoir pris en compte les observations ci-dessus.</p>"
                            +
                            "<p>Pour toute question ou clarification, n'hésitez pas à nous contacter.</p>" +
                            "<p style='margin-top: 30px;'>Cordialement,</p>" +
                            "<p><strong>Direction Générale de la Protection Sociale</strong></p>" +
                            "</div>" +
                            "</body>" +
                            "</html>",
                    nomMutuelle, codeDemande, nomMutuelle, motifRejet);

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);

            System.out.println("✅ Email de rejet de demande envoyé à " + destinataire);

        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email de rejet : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Envoyer un email de récépissé de demande d'agrément avec un lien de
     * téléchargement du PDF
     * 
     * @param destinataire           Email de la structure
     * @param nomStructure           Nom complet de la structure
     * @param cheminRelatifRecepisse Chemin relatif du PDF du récépissé (ex:
     *                               uploads/recipisse/{id}/{uuid}.pdf)
     */
    @Async
    public void envoyerEmailRecepisse(String destinataire, String nomStructure, String cheminRelatifRecepisse) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(emailFrom);
            helper.setTo(destinataire);
            helper.setSubject("📋 Récépissé de dépôt de demande d'agrément");

            // URL de téléchargement du récépissé (chemin direct vers le fichier statique)
            String urlTelechargement = apiBaseUrl + "/" + cheminRelatifRecepisse;

            String contenuHtml = "<!DOCTYPE html>" +
                    "<html>" +
                    "<head>" +
                    "    <meta charset='UTF-8'>" +
                    "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                    "</head>" +
                    "<body style='margin: 0; padding: 0; font-family: \"Segoe UI\", Tahoma, Geneva, Verdana, sans-serif; background-color: #f4f7fa;'>"
                    +
                    "    <table width='100%' cellpadding='0' cellspacing='0' style='background-color: #f4f4f4; padding: 20px;'>"
                    +
                    "        <tr>" +
                    "            <td align='center'>" +
                    "                <table width='700' cellpadding='0' cellspacing='0' style='background-color: #ffffff; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>"
                    +
                    "                    <!-- Header -->" +
                    "                    <tr>" +
                    "                        <td style='background: linear-gradient(135deg, #1e7e5f 0%, #0d4a3a 100%); padding: 40px 30px; text-align: center;'>"
                    +
                    "                            <h1 style='color: #ffffff; margin: 0; font-size: 28px; font-weight: bold;'>📋 Récépissé de dépôt</h1>"
                    +
                    "                            <p style='color: #d4f4e7; margin: 10px 0 0 0; font-size: 16px;'>Demande d'agrément</p>"
                    +
                    "                        </td>" +
                    "                    </tr>" +
                    "                    <!-- Content -->" +
                    "                    <tr>" +
                    "                        <td style='padding: 40px 30px; color: #333333; font-size: 15px; line-height: 24px;'>"
                    +
                    "                            <p>Nous accusons réception de votre demande d'agrément pour <strong>"
                    + nomStructure + "</strong>.</p>" +
                    "                            <p>Vous trouverez ci-dessous votre récépissé de dépôt en format PDF.</p>"
                    +
                    "                            <!-- Download Button -->" +
                    "                            <div style='text-align: center; margin: 30px 0;'>" +
                    "                                <a href=\"" + urlTelechargement
                    + "\" target=\"_blank\" style='display: inline-block; background-color: #1e7e5f; color: #ffffff; padding: 15px 40px; text-decoration: none; border-radius: 6px; font-weight: bold; font-size: 16px; border: 2px solid #1e7e5f;'>Télécharger le récépissé</a>"
                    +
                    "                            </div>" +
                    "                            <!-- Fallback URL -->" +
                    "                            <div style='background-color: #f5f5f5; padding: 15px; border-radius: 6px; margin: 20px 0; font-size: 13px; word-break: break-all;'>"
                    +
                    "                                <p style='margin: 0 0 10px 0; color: #666666;'><strong>Lien de téléchargement :</strong></p>"
                    +
                    "                                <a href='" + urlTelechargement
                    + "' style='color: #1e7e5f; text-decoration: underline;'>" + urlTelechargement + "</a>" +
                    "                            </div>" +
                    "                            <!-- Important Notes -->" +
                    "                            <div style='background-color: #e8f5e9; padding: 20px; border-radius: 6px; border-left: 4px solid #1e7e5f; margin: 20px 0;'>"
                    +
                    "                                <p style='margin-top: 0; color: #1e7e5f; font-weight: bold;'>ℹ️ Points importants :</p>"
                    +
                    "                                <ul style='margin: 10px 0; padding-left: 20px; color: #333333;'>" +
                    "                                    <li>Votre dossier sera examiné par le Comité Technique de la Mutualité Sociale (COTEMS)</li>"
                    +
                    "                                    <li>Une décision sera prise à l'issue de cette instruction</li>"
                    +
                    "                                    <li>Conservez ce récépissé comme preuve de votre demande</li>"
                    +
                    "                                </ul>" +
                    "                            </div>" +
                    "                        </td>" +
                    "                    </tr>" +
                    "                    <!-- Footer -->" +
                    "                    <tr>" +
                    "                        <td style='background-color: #f8f9fa; padding: 25px 30px; text-align: center; border-top: 1px solid #e9ecef;'>"
                    +
                    "                            <p style='color: #6c757d; font-size: 13px; margin: 0 0 10px 0;'>Direction Générale de la Protection Sociale (DGPS)</p>"
                    +
                    "                            <p style='color: #6c757d; font-size: 13px; margin: 0;'>© 2026 Plateforme Nationale des Mutuelles Sociales. Tous droits réservés.</p>"
                    +
                    "                        </td>" +
                    "                    </tr>" +
                    "                </table>" +
                    "            </td>" +
                    "        </tr>" +
                    "    </table>" +
                    "</body>" +
                    "</html>";

            helper.setText(contenuHtml, true);
            mailSender.send(mimeMessage);

            System.out.println("✅ Email de récépissé (avec lien de téléchargement) envoyé à " + destinataire);

        } catch (MessagingException e) {
            System.err.println("❌ Erreur d'envoi d'email de récépissé : " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ Erreur technique lors de l'envoi du récépissé : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
