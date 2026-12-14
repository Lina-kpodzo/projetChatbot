package org.ldv.projetchatbott.model.dao

import org.ldv.projetchatbott.model.entity.Conversation
import org.ldv.projetchatbott.model.entity.Utilisateur
import org.springframework.data.jpa.repository.JpaRepository

interface ConversationDAO : JpaRepository<Conversation, Long> {
    fun findAllByOrderByDateDerniereModificationDesc(): List<Conversation>
}
