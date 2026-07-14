package sn.isep.at.gestion_etudiants.service;

import sn.isep.at.gestion_etudiants.entities.Etudiant;
import sn.isep.at.gestion_etudiants.repository.EtudiantRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    public EtudiantService(EtudiantRepository etudiantRepository) {
        this.etudiantRepository = etudiantRepository;
    }

    public Etudiant ajouter(Etudiant etudiant) {
        return etudiantRepository.save(etudiant);
    }

    // Version modifiée pour correspondre à l'appel du contrôleur : modifier(Long id, Etudiant details)
    public Etudiant modifier(Long id, Etudiant etudiantDetails) {
        return etudiantRepository.findById(id).map(etudiant -> {
            etudiant.setMatricule(etudiantDetails.getMatricule());
            etudiant.setPrenom(etudiantDetails.getPrenom());
            etudiant.setNom(etudiantDetails.getNom());
            etudiant.setEmail(etudiantDetails.getEmail());
            etudiant.setDateNaissance(etudiantDetails.getDateNaissance());
            etudiant.setLieuNaissance(etudiantDetails.getLieuNaissance());
            etudiant.setNationalite(etudiantDetails.getNationalite());
            return etudiantRepository.save(etudiant);
        }).orElseThrow(() -> new RuntimeException("Étudiant introuvable avec l'id : " + id));
    }

    public void supprimer(Long id) {
        etudiantRepository.deleteById(id);
    }

    public Optional<Etudiant> rechercher(Long id) {
        return etudiantRepository.findById(id);
    }

    public List<Etudiant> lister() {
        return etudiantRepository.findAll();
    }

    // ==========================================
    //       MÉTHODES DE VALIDATION ADAPTÉES
    // ==========================================

    public boolean matriculeExisteDeja(String matricule, Long idExistant) {
        if (idExistant == null) {
            // Cas de la création : on vérifie juste si le matricule existe
            return etudiantRepository.existsByMatricule(matricule);
        }
        // Cas de la modification : on vérifie si un AUTRE étudiant possède déjà ce matricule
        return etudiantRepository.existsByMatriculeAndIdNot(matricule, idExistant);
    }

    public boolean emailExisteDeja(String email, Long idExistant) {
        if (idExistant == null) {
            // Cas de la création : on vérifie juste si l'email existe
            return etudiantRepository.existsByEmail(email);
        }
        // Cas de la modification : on vérifie si un AUTRE étudiant possède déjà cet email
        return etudiantRepository.existsByEmailAndIdNot(email, idExistant);
    }

    // ==========================================
    //            FONCTIONNALITÉS BONUS
    // ==========================================

    // Recherche d'un étudiant par son matricule unique
    public Optional<Etudiant> rechercherParMatricule(String matricule) {
        return etudiantRepository.findByMatricule(matricule);
    }

    // Liste des étudiants triés par ordre alphabétique de leur nom (A-Z)[cite: 1]
    public List<Etudiant> listerTriesParNom() {
        return etudiantRepository.findAllByOrderByNomAsc();
    }
}