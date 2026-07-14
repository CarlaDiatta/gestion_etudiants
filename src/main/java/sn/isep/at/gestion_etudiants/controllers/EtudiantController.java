package sn.isep.at.gestion_etudiants.controllers;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.isep.at.gestion_etudiants.entities.Etudiant;
import sn.isep.at.gestion_etudiants.service.EtudiantService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/etudiants")
@Tag(name = "Gestion des Étudiants", description = "API REST CRUD pour gérer les étudiants de l'ISEP-AT[cite: 1]")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @PostMapping
    @Operation(summary = "Ajouter un étudiant", description = "Enregistre un nouvel étudiant dans le système après validations manuelles[cite: 1].")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Étudiant créé avec succès[cite: 1]"),
            @ApiResponse(responseCode = "400", description = "Donnée obligatoire manquante[cite: 1]"),
            @ApiResponse(responseCode = "409", description = "Conflit : Le matricule ou l'email existe déjà[cite: 1]")
    })
    public ResponseEntity<Object> ajouter(@RequestBody Etudiant etudiant) {
        ResponseEntity<Object> validation = validerEtudiant(etudiant, null);
        if (validation != null) {
            return validation;
        }

        Etudiant nouvelEtudiant = etudiantService.ajouter(etudiant);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouvelEtudiant);
    }

    @GetMapping
    @Operation(summary = "Lister les étudiants", description = "Récupère la liste de tous les étudiants enregistrés[cite: 1].")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    public List<Etudiant> lister() {
        return etudiantService.lister();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Rechercher un étudiant", description = "Trouve un étudiant à partir de son identifiant unique[cite: 1].")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable[cite: 1]")
    })
    public ResponseEntity<Object> rechercher(
            @Parameter(description = "Identifiant de l'étudiant à rechercher", example = "1")
            @PathVariable Long id) {

        Optional<Etudiant> etudiant = etudiantService.rechercher(id);
        if (etudiant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErreurResponse(404, "Étudiant introuvable.[cite: 1]"));
        }
        return ResponseEntity.ok(etudiant.get());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un étudiant", description = "Met à jour les informations d'un étudiant existant[cite: 1].")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Modification réussie[cite: 1]"),
            @ApiResponse(responseCode = "400", description = "Donnée obligatoire manquante[cite: 1]"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable[cite: 1]"),
            @ApiResponse(responseCode = "409", description = "Conflit : Le matricule ou l'email est déjà utilisé par un autre étudiant[cite: 1]")
    })
    public ResponseEntity<Object> modifier(
            @Parameter(description = "Identifiant de l'étudiant à modifier", example = "1")
            @PathVariable Long id,
            @RequestBody Etudiant etudiantDetails) {

        Optional<Etudiant> etudiantExistant = etudiantService.rechercher(id);
        if (etudiantExistant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErreurResponse(404, "Étudiant introuvable.[cite: 1]"));
        }

        ResponseEntity<Object> validation = validerEtudiant(etudiantDetails, id);
        if (validation != null) {
            return validation;
        }

        Etudiant etudiantModifie = etudiantService.modifier(id, etudiantDetails);
        return ResponseEntity.ok(etudiantModifie);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un étudiant", description = "Supprime définitivement un étudiant de la base de données[cite: 1].")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Suppression réussie[cite: 1]"),
            @ApiResponse(responseCode = "404", description = "Étudiant introuvable[cite: 1]")
    })
    public ResponseEntity<Object> supprimer(
            @Parameter(description = "Identifiant de l'étudiant à supprimer", example = "1")
            @PathVariable Long id) {

        Optional<Etudiant> etudiant = etudiantService.rechercher(id);
        if (etudiant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErreurResponse(404, "Étudiant introuvable.[cite: 1]"));
        }

        etudiantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    //            FONCTIONNALITÉS BONUS[cite: 1]
    // ==========================================

    @GetMapping("/recherche/{matricule}")
    @Operation(
            summary = "Rechercher par matricule (Bonus)",
            description = "Permet de trouver un étudiant spécifique grâce à son matricule unique[cite: 1]."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Étudiant trouvé"),
            @ApiResponse(responseCode = "404", description = "Aucun étudiant ne possède ce matricule")
    })
    public ResponseEntity<Object> rechercherParMatricule(
            @Parameter(description = "Le matricule de l'étudiant à rechercher", example = "ET001")
            @PathVariable String matricule) {

        Optional<Etudiant> etudiant = etudiantService.rechercherParMatricule(matricule);
        if (etudiant.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErreurResponse(404, "Aucun étudiant trouvé avec ce matricule."));
        }
        return ResponseEntity.ok(etudiant.get());
    }

    @GetMapping("/tri")
    @Operation(
            summary = "Lister trié par nom (Bonus)",
            description = "Récupère la liste de tous les étudiants triés par ordre alphabétique de nom[cite: 1]."
    )
    @ApiResponse(responseCode = "200", description = "Liste triée récupérée avec succès")
    public List<Etudiant> listerTries() {
        return etudiantService.listerTriesParNom();
    }

    // ==========================================
    //      VALIDATIONS MANUELLES REQUISES[cite: 1]
    // ==========================================

    private ResponseEntity<Object> validerEtudiant(Etudiant etudiant, Long idExistant) {
        if (etudiant.getMatricule() == null || etudiant.getMatricule().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "Le matricule est obligatoire.[cite: 1]"));
        }
        if (etudiant.getPrenom() == null || etudiant.getPrenom().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "Le prénom est obligatoire.[cite: 1]"));
        }
        if (etudiant.getNom() == null || etudiant.getNom().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "Le nom est obligatoire.[cite: 1]"));
        }
        if (etudiant.getEmail() == null || etudiant.getEmail().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "L'email est obligatoire.[cite: 1]"));
        }
        if (etudiant.getDateNaissance() == null) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "La date de naissance est obligatoire.[cite: 1]"));
        }
        if (etudiant.getLieuNaissance() == null || etudiant.getLieuNaissance().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "Le lieu de naissance est obligatoire.[cite: 1]"));
        }
        if (etudiant.getNationalite() == null || etudiant.getNationalite().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ErreurResponse(400, "La nationalité est obligatoire.[cite: 1]"));
        }

        // Vérification d'unicité du Matricule
        if (etudiantService.matriculeExisteDeja(etudiant.getMatricule(), idExistant)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErreurResponse(409, "Matricule déjà existant.[cite: 1]"));
        }

        // Vérification d'unicité de l'Email
        if (etudiantService.emailExisteDeja(etudiant.getEmail(), idExistant)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErreurResponse(409, "Email déjà existant.[cite: 1]"));
        }

        return null; // Tout est valide !
    }

    // ==========================================
    //    CLASSE FORMATÉE POUR LES ERREURS[cite: 1]
    // ==========================================

    public static class ErreurResponse {
        private int code;
        private String msg;

        public ErreurResponse(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getMsg() {
            return msg;
        }

        public void setMsg(String msg) {
            this.msg = msg;
        }
    }
}