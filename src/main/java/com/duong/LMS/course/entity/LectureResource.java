package com.duong.LMS.course.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "lecture_resources")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class LectureResource {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResourceType type;  // PDF, ZIP, CODE, ...

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lectureId", nullable = false)
    private Lecture lecture;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        LectureResource that = (LectureResource) o;
        return Objects.equals(id, that.id) && type == that.type && Objects.equals(title, that.title) && Objects.equals(url, that.url) && Objects.equals(lecture, that.lecture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, title, url, lecture);
    }
}
