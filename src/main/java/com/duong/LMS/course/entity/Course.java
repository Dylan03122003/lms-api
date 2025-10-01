package com.duong.LMS.course.entity;

import com.duong.LMS.category.entity.Category;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "courses")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(length = 240, nullable = false)
    private String subtitle;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String thumbnail;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private CourseStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private CourseLevel level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ElementCollection
    @CollectionTable(name = "course_objectives", joinColumns = @JoinColumn(name = "course_id"))
    @Column(name = "objective", length = 300, nullable = false)
    @OrderColumn(name = "sort_index")
    @Builder.Default
    private List<String> objectives = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "sort_index") // keep if you care about ordering
    @Builder.Default
    private List<Section> sections = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /* Helper methods for bidirectional relations */
    public void addSection(Section section) {
        sections.add(section);
        section.setCourse(this);
    }
    public void addSection(int index, Section section) {
        sections.add(index, section);
        section.setCourse(this);
    }
    public void removeSection(Section section) {
        sections.remove(section);
        section.setCourse(null);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Course that = (Course) o;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title) && Objects.equals(subtitle, that.subtitle) && Objects.equals(description, that.description) && level == that.level && Objects.equals(category, that.category) && Objects.equals(objectives, that.objectives) && Objects.equals(sections, that.sections) && Objects.equals(createdAt, that.createdAt) && Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, subtitle, description, level, category, objectives, sections, createdAt, updatedAt);
    }
}

