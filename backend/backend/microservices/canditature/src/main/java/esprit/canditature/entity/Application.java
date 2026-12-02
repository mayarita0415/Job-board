package esprit.canditature.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"candidate_id", "job_id"}))
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "candidate_id", nullable = false)
    public Long candidateId;

    @Column(name = "job_id", nullable = false)
    public Long jobId;

    @Column(nullable = false, length = 2000)
    public String motivation;

    public LocalDate applicationDate;
}