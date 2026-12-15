package org.ldv.projetchatbott.controller

import org.ldv.projetchatbott.model.dao.UtilisateurDao
import org.ldv.projetchatbott.model.entity.Utilisateur
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute

@ControllerAdvice
class GlobalModelAdvice(
    private val utilisateurDao: UtilisateurDao
) {

    // Ajouté automatiquement au modèle de toutes les pages
    @ModelAttribute("utilisateur")
    fun utilisateurConnecte(authentication: Authentication?): Utilisateur? {
        if (authentication == null || !authentication.isAuthenticated) return null
        return utilisateurDao.findByEmailIgnoreCase(authentication.name)
    }
}