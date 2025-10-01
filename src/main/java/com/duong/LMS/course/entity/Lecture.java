package com.duong.LMS.course.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "lectures")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Lecture {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 180)
    private String title;

    // Store seconds as an integer for portability
    private Integer durationSeconds;   // e.g., 5*60 + 20 = 320

    private String videoKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sectionId", nullable = false)
    private Section section;

    @OneToMany(mappedBy = "lecture", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LectureResource> resources = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Lecture that = (Lecture) o;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title) && Objects.equals(durationSeconds, that.durationSeconds) && Objects.equals(videoKey, that.videoKey) && Objects.equals(section, that.section) && Objects.equals(resources, that.resources);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, durationSeconds, videoKey, section, resources);
    }

    //    @OneToMany(mappedBy = "lecture", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<LectureResource> resources = new ArrayList<>();


    /* Convenience */
//    public void addResource(LectureResource r) {
//        resources.add(r);
//        r.setLecture(this);
//    }
//
//    /* Optional helper for converting to/from Duration */
//    public void setDuration(Duration duration) {
//        this.durationSeconds = (duration == null) ? null : (int) duration.getSeconds();
//    }
}
