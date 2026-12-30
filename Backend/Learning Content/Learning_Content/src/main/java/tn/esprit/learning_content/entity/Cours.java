package tn.esprit.learning_content.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "cours")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 255)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveau_cecrl", nullable = false, length = 10)
    private NiveauCECRL niveauCECRL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Langue langue;

    @Column(nullable = false)
    private Integer duree;

    @Column(name = "est_publie", nullable = false)
    private Boolean estPublie = false;

    @Column(name = "author_id", length = 100)
    private String authorId = "trainer-01";

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    @JsonManagedReference("cours-lecons")
    private List<Lecon> lecons = new ArrayList<>();

    public void ajouterLecon(Lecon lecon) {
        lecons.add(lecon);
        lecon.setCours(this);
    }

    public boolean supprimerLecon(UUID leconId) {
        return lecons.removeIf(l -> leconId.equals(l.getId()));
    }
}
