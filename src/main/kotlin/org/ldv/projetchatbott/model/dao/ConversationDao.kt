package org.ldv.projetchatbott.model.dao

import org.ldv.projetchatbott.model.entity.Conversation
import org.ldv.projetchatbott.model.entity.Utilisateur
import org.springframework.data.jpa.repository.JpaRepository

interface ConversationDAO : JpaRepository<Conversation, Long> {
    fun findAllByUtilisateurOrderByDateDerniereModificationDesc(utilisateur: Utilisateur): List<Conversation>
    fun findByIdAndUtilisateur(id: Long, utilisateur: Utilisateur): Conversation?
}
