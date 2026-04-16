package org.daniil3006.catservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.daniil3006.commonlib.enums.Breeds;
import org.daniil3006.commonlib.enums.Colors;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cats")
public class Cat {

    public Cat(String name, LocalDate birthday, Colors color, Breeds breed, Long ownerId) {
        this.name = name;
        this.birthday = birthday;
        this.color = color;
        this.breed = breed;
        this.ownerId = ownerId;
        this.friends = new ArrayList<>();
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "color")
    @Enumerated(EnumType.STRING)
    private Colors color;

    @Column(name = "breed")
    @Enumerated(EnumType.STRING)
    private Breeds breed;

    @Column(name = "owner_id")
    private Long ownerId;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "cat_friends",
            joinColumns = @JoinColumn(name = "cat_id"),
            inverseJoinColumns = @JoinColumn(name = "friend_id"))
    private List<Cat> friends;

    @Override
    public String toString() {
        return "ID: " + id + "\n" + "Name: " + name + "\n" + "Color: " + color + "\n" + "Breed: " + breed + "\n" + "Owner ID: " + ownerId;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }

        Cat cat = (Cat) obj;
        return id == cat.id;
    }
}
