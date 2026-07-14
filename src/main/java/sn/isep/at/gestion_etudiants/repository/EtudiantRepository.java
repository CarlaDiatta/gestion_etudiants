package sn.isep.at.gestion_etudiants.repository;

import sn.isep.at.gestion_etudiants.entities.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // Vérifier si un matricule existe déjà
    boolean existsByMatricule(String matricule);

    // Vérifier si un email existe déjà
    boolean existsByEmail(String email);

    // Utile pour la modification : vérifier si le matricule existe chez un AUTRE étudiant
    boolean existsByMatriculeAndIdNot(String matricule, Long id);

    // Utile pour la modification : vérifier si l'email existe chez un AUTRE étudiant
    boolean existsByEmailAndIdNot(String email, Long id);

    // Pour le bonus : Trouver un étudiant grâce à son matricule
    java.util.Optional<Etudiant> findByMatricule(String matricule);

    // Pour le bonus : Lister tous les étudiants triés par nom (A-Z)
    java.util.List<Etudiant> findAllByOrderByNomAsc();
}

