package org.ldv.projetchatbott.config

import org.ldv.projetchatbott.model.dao.FourniseurIADAO
import org.ldv.projetchatbott.model.dao.ModeleIADAO
import org.ldv.projetchatbott.model.dao.RoleDao
import org.ldv.projetchatbott.model.dao.UtilisateurDao
import org.ldv.projetchatbott.model.entity.FourniseurIA
import org.ldv.projetchatbott.model.entity.ModeleIA
import org.ldv.projetchatbott.model.entity.Role
import org.ldv.projetchatbott.model.entity.Utilisateur
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
class DataInitializer(
    private val fourniseurIADAO: FourniseurIADAO,
    private val modeleIADAO: ModeleIADAO,
    private val roleDao: RoleDao,
    private val utilisateurDao: UtilisateurDao,
    private val passwordEncoder: PasswordEncoder
) {

    @Bean
    fun initData() = CommandLineRunner {

        // Vérifier si le fournisseur Mistral existe déjà
        val mistral = fourniseurIADAO.findAll()
            .firstOrNull { it.nom == "Mistral" }
            ?: fourniseurIADAO.save(
                FourniseurIA(
                    nom = "Mistral",
                    cheminLogo = "/images/mistral.png",
                    description = "Fournisseur français de modèles d'intelligence artificielle."
                )
            )

        val gemini = fourniseurIADAO.findAll()
            .firstOrNull { it.nom == "Gemini" }
            ?: fourniseurIADAO.save(
                FourniseurIA(
                    nom = "Gemini",
                    cheminLogo = "/images/gemini.png",
                    description = "Modèles d'intelligence artificielle de Google."
                )
            )

        // Modèles à initialiser
        val modeles = listOf(
            ModeleIA(
                nom = "gemini-3.8-flash",
                urlAPI = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent",
                description = "Modèle rapide et polyvalent.",
                cheminLogo = "/images/gemini.png",
                fourniseurIA = gemini
            ),
            ModeleIA(
                nom = "gemini-3.5-flash-lite",
                urlAPI = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent",
                description = "Modèle rapide pour les tâches simples.",
                cheminLogo = "/images/gemini.png",
                fourniseurIA = gemini
            ),
            ModeleIA(
                nom = "mistral-small-latest",
                urlAPI = "https://api.mistral.ai/v1/chat/completions",
                description = "Modèle léger pour les conversations et les tâches courantes.",
                cheminLogo = "/images/mistral.png",
                fourniseurIA = mistral
            ),
            ModeleIA(
                nom = "mistral-medium-latest",
                urlAPI = "https://api.mistral.ai/v1/chat/completions",
                description = "Modèle plus avancé pour les tâches complexes.",
                cheminLogo = "/images/mistral.png",
                fourniseurIA = mistral
            )
        )

        // Éviter de recréer les modèles à chaque démarrage
        for (modele in modeles) {
            val existe = modeleIADAO.findAll()
                .any { it.nom == modele.nom }

            if (!existe) {
                modeleIADAO.save(modele)
            }
        }

        // Les rôles
        val roles = roleDao.findAll()
        if (roles.isEmpty()) {
            roleDao.save(Role(nom = "Utilisateur", nomLogique = "ROLE_USER"))
            roleDao.save(Role(nom = "Administrateur", nomLogique = "ROLE_ADMIN"))
        }
        val roleAdmin = roleDao.findAll().first { it.nomLogique == "ROLE_ADMIN" }
        val roleUser = roleDao.findAll().first { it.nomLogique == "ROLE_USER" }

        // Les utilisateurs
        val utilisateurs = utilisateurDao.findAll()
        if (utilisateurs.isEmpty()) {
            utilisateurDao.save(
                Utilisateur(
                    prenom = "Timothée",
                    nom = "Moulin",
                    email = "admin@email.com",
                    motDePasse = passwordEncoder.encode("admin123") ?: "",
                    role = roleAdmin
                )
            )
            utilisateurDao.save(
                Utilisateur(
                    prenom = "Lina",
                    nom = "Kpodzo",
                    email = "kpodzolina@gmail.com",
                    motDePasse = passwordEncoder.encode("lili123") ?: "",
                    role = roleUser
                )
            )
        }
    }
}