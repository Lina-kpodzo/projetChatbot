package org.ldv.projetchatbott.service

import org.ldv.projetchatbott.model.dao.UtilisateurDao
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val utilisateurDao: UtilisateurDao
) : UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        val utilisateur = utilisateurDao.findByEmailIgnoreCase(email)
            ?: throw UsernameNotFoundException("Utilisateur introuvable")

        return User.builder()
            .username(utilisateur.email)
            .password(utilisateur.motDePasse)
            .authorities(utilisateur.role.nomLogique)
            .disabled(!utilisateur.actif)
            .build()
    }
}