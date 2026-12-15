package org.ldv.projetchatbott.controller

import org.springframework.security.core.Authentication
import org.ldv.projetchatbott.model.dao.ConversationDAO
import org.ldv.projetchatbott.model.dao.MessageDAO
import org.ldv.projetchatbott.model.dao.ModeleIADAO
import org.ldv.projetchatbott.model.dao.UtilisateurDao
import org.ldv.projetchatbott.model.entity.Conversation
import org.ldv.projetchatbott.model.entity.Message
import org.ldv.projetchatbott.model.entity.ModeleIA
import org.ldv.projetchatbott.model.entity.TypeMessage
import org.ldv.projetchatbott.model.entity.Utilisateur
import org.ldv.projetchatbott.service.IAServiceFactory
import org.springframework.http.HttpStatus
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@Controller
class ChatController(
    private val iaServiceFactory: IAServiceFactory,
    private val conversationDAO: ConversationDAO,
    private val messageDAO: MessageDAO,
    private val modeleIADAO: ModeleIADAO,
    private val utilisateurDao: UtilisateurDao
) {

    @GetMapping("/")
    fun accueil(model: Model, authentication: Authentication): String {
        val utilisateur = getUtilisateurConnecte(authentication)
        model.addAttribute("utilisateur", utilisateur)
        model.addAttribute("conversation", null)
        model.addAttribute("modeles", modeleIADAO.findAll())
        model.addAttribute("messages", emptyList<Message>())
        model.addAttribute("conversations",
            conversationDAO.findAllByUtilisateurOrderByDateDerniereModificationDesc(utilisateur))
        return "utilisateur/chat"
    }

    @PostMapping("/conversations")
    fun creerConversation(
        @RequestParam prompt: String,
        @RequestParam idModele: Long,
        authentication: Authentication
    ): String {
        val utilisateur = getUtilisateurConnecte(authentication)

        val modele = modeleIADAO.findById(idModele)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Modèle IA introuvable") }

        val maintenant = LocalDateTime.now()
        val conversation = conversationDAO.save(
            Conversation(
                titre = prompt.take(50),
                dateCreation = maintenant,
                dateDerniereModification = maintenant,
                modeleIA = modele,
                utilisateur = utilisateur
            )
        )

        messageDAO.save(
            Message(
                contenu = prompt,
                dateCreation = LocalDateTime.now(),
                typeMessage = TypeMessage.UTILISATEUR,
                conversation = conversation
            )
        )

        obtenirEtSauvegarderReponse(prompt, modele, conversation)

        conversation.dateDerniereModification = LocalDateTime.now()
        conversationDAO.save(conversation)

        return "redirect:/conversations/${conversation.id}"
    }

    @GetMapping("/conversations/{id}")
    fun afficherConversation(@PathVariable id: Long, model: Model, authentication: Authentication): String {
        val utilisateur = getUtilisateurConnecte(authentication)
        model.addAttribute("utilisateur", utilisateur)
        val conversation = conversationDAO.findByIdAndUtilisateur(id, utilisateur)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable")
        model.addAttribute("conversations",
            conversationDAO.findAllByUtilisateurOrderByDateDerniereModificationDesc(utilisateur))
        model.addAttribute("conversation", conversation)
        model.addAttribute("messages", conversation.messages.sortedBy { it.dateCreation })
        return "utilisateur/chat"
    }

    @PostMapping("/conversations/{id}/messages")
    fun envoyerMessage(
        @PathVariable id: Long,
        @RequestParam prompt: String,
        authentication: Authentication
    ): String {
        val utilisateur = getUtilisateurConnecte(authentication)

        val conversation = conversationDAO.findByIdAndUtilisateur(id, utilisateur)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation introuvable")

        messageDAO.save(
            Message(
                contenu = prompt,
                dateCreation = LocalDateTime.now(),
                typeMessage = TypeMessage.UTILISATEUR,
                conversation = conversation
            )
        )

        val modele = conversation.modeleIA
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Conversation sans modèle IA")
        obtenirEtSauvegarderReponse(prompt, modele, conversation)

        conversation.dateDerniereModification = LocalDateTime.now()
        conversationDAO.save(conversation)

        return "redirect:/conversations/$id"
    }

    // Appelle l'IA et enregistre la réponse. En cas d'échec, l'erreur est enregistrée
    // comme message pour être visible dans la conversation.
    private fun obtenirEtSauvegarderReponse(prompt: String, modele: ModeleIA, conversation: Conversation) {
        val texte = try {
            iaServiceFactory.getService(modele).envoyerPrompt(prompt, modele)
        } catch (e: Exception) {
            println("Erreur lors de l'appel au modèle ${modele.nom} : ${e.javaClass.simpleName} - ${e.message}")
            e.printStackTrace()
            "⚠️ Erreur lors de l'appel à ${modele.nom} : ${e.javaClass.simpleName} - ${e.message}"
        }
        messageDAO.save(
            Message(
                contenu = texte,
                dateCreation = LocalDateTime.now(),
                typeMessage = TypeMessage.ASSISTANT,
                conversation = conversation
            )
        )
    }
    fun getUtilisateurConnecte(authentication: Authentication): Utilisateur {
        val email = authentication.name
        return utilisateurDao.findByEmailIgnoreCase(email)
            ?: throw UsernameNotFoundException("Utilisateur introuvable")
    }
}