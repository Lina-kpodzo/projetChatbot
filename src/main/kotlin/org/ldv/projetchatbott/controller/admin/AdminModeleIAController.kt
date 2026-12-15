package org.ldv.projetchatbott.controller.admin

import org.ldv.projetchatbott.model.dao.ConversationDAO
import org.ldv.projetchatbott.model.dao.FourniseurIADAO
import org.ldv.projetchatbott.model.dao.ModeleIADAO
import org.ldv.projetchatbott.model.entity.ModeleIA
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.support.RedirectAttributes

@Controller
@RequestMapping("/admin/modeles-ia")
class AdminModeleIAController(
    private val modeleIADAO: ModeleIADAO,
    private val fourniseurIADAO: FourniseurIADAO,
    private val conversationDAO: ConversationDAO
) {

    // GET /admin/modeles-ia : liste des modèles
    @GetMapping
    fun index(model: Model): String {
        model.addAttribute("modelesIA", modeleIADAO.findAll())
        return "admin/modeleIA/index"
    }

    // GET /admin/modeles-ia/create : formulaire de création
    @GetMapping("/create")
    fun create(model: Model): String {
        model.addAttribute("fourniseursIA", fourniseurIADAO.findAll())
        return "admin/modeleIA/create"
    }

    // POST /admin/modeles-ia : enregistrement d'un nouveau modèle
    @PostMapping
    fun store(
        @RequestParam nom: String,
        @RequestParam urlAPI: String,
        @RequestParam description: String,
        @RequestParam cheminLogo: String,
        @RequestParam fourniseurIAId: Long,
        redirectAttributes: RedirectAttributes
    ): String {
        if (nom.isBlank() || urlAPI.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom et l'URL sont obligatoires")
        }
        val fourniseurIA = fourniseurIADAO.findById(fourniseurIAId)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Fournisseur IA introuvable") }

        val modeleIA = ModeleIA(
            nom = nom,
            urlAPI = urlAPI,
            description = description,
            cheminLogo = cheminLogo,
            fourniseurIA = fourniseurIA
        )
        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute("succes", "Le modèle IA a été créé avec succès.")
        return "redirect:/admin/modeles-ia"
    }

    // GET /admin/modeles-ia/{id} : détails d'un modèle
    @GetMapping("/{id}")
    fun show(@PathVariable id: Long, model: Model): String {
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable") }
        model.addAttribute("modeleIA", modeleIA)
        return "admin/modeleIA/show"
    }

    // GET /admin/modeles-ia/{id}/edit : formulaire de modification
    @GetMapping("/{id}/edit")
    fun edit(@PathVariable id: Long, model: Model): String {
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable") }
        model.addAttribute("modeleIA", modeleIA)
        model.addAttribute("fourniseursIA", fourniseurIADAO.findAll())
        return "admin/modeleIA/edit"
    }

    // PUT /admin/modeles-ia/{id} : enregistrement des modifications
    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestParam nom: String,
        @RequestParam urlAPI: String,
        @RequestParam description: String,
        @RequestParam cheminLogo: String,
        @RequestParam fourniseurIAId: Long,
        redirectAttributes: RedirectAttributes
    ): String {
        if (nom.isBlank() || urlAPI.isBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nom et l'URL sont obligatoires")
        }
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable") }
        val fourniseurIA = fourniseurIADAO.findById(fourniseurIAId)
            .orElseThrow { ResponseStatusException(HttpStatus.BAD_REQUEST, "Fournisseur IA introuvable") }

        modeleIA.nom = nom
        modeleIA.urlAPI = urlAPI
        modeleIA.description = description
        modeleIA.cheminLogo = cheminLogo
        modeleIA.fourniseurIA = fourniseurIA
        modeleIADAO.save(modeleIA)

        redirectAttributes.addFlashAttribute("succes", "Le modèle IA a été modifié avec succès.")
        return "redirect:/admin/modeles-ia"
    }

    // DELETE /admin/modeles-ia/{id} : suppression
    @DeleteMapping("/{id}")
    fun destroy(@PathVariable id: Long, redirectAttributes: RedirectAttributes): String {
        val modeleIA = modeleIADAO.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Modèle IA introuvable") }

        if (conversationDAO.existsByModeleIA(modeleIA)) {
            redirectAttributes.addFlashAttribute("erreur", "Ce modèle IA est utilisé dans une conversation.")
        } else {
            try {
                modeleIADAO.delete(modeleIA)
                redirectAttributes.addFlashAttribute("succes", "Le modèle IA a été supprimé avec succès.")
            } catch (exception: DataIntegrityViolationException) {
                redirectAttributes.addFlashAttribute("erreur", "Ce modèle IA ne peut pas être supprimé.")
            }
        }
        return "redirect:/admin/modeles-ia"
    }
}