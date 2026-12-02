package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.*;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class CandidatureService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(ApplicationRepository repository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public CandidatureResponse create(CandidatureRequest request) {

        if (request.candidateId() == null ||
                request.jobId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identifiants obligatoires");
        }

        // Regle 1 : verifier le candidat
        Candidate candidate =
                candidatClient.findById(request.candidateId());

        // Regle 2 : verifier le job
        JobResponse job =
                jobClient.findById(request.jobId());

        // Regle 3 : job disponible
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Job non disponible");
        }

        // Regle 4 : verifier les doublons
        if (repository.existsByCandidateIdAndJobId(
                request.candidateId(), request.jobId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Candidature deja existante");
        }

        // Regle 5 : verifier la date
        LocalDate date = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();

        if (date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date dans le futur");
        }

        if (request.motivation() == null ||
                request.motivation().isBlank() ||
                request.motivation().length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Motivation invalide");
        }

        Application app = new Application();

        app.candidateId = request.candidateId();
        app.jobId = request.jobId();
        app.motivation = request.motivation();
        app.applicationDate = date;

        Application saved = repository.save(app);

        return new CandidatureResponse(
                saved.id,
                saved.motivation,
                saved.applicationDate,
                candidate,
                job
        );
    }

    public List<Application> findAll(Long candidateId,
                                     Long jobId) {
        return repository.findAll().stream()
                .filter(a -> candidateId == null ||
                        candidateId.equals(a.candidateId))
                .filter(a -> jobId == null ||
                        jobId.equals(a.jobId))
                .toList();
    }

    private Application findApplication(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"));
    }

    public CandidatureResponse findById(Long id) {

        Application app = findApplication(id);

        Candidate candidate =
                candidatClient.findById(app.candidateId);

        JobResponse job =
                jobClient.findById(app.jobId);

        return new CandidatureResponse(
                app.id,
                app.motivation,
                app.applicationDate,
                candidate,
                job
        );
    }

    public Application update(Long id,
                              CandidatureRequest request) {

        Application app = findApplication(id);

        if (request.motivation() != null) {

            if (request.motivation().isBlank() ||
                    request.motivation().length() > 2000) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Motivation invalide");
            }

            app.motivation = request.motivation();
        }

        if (request.applicationDate() != null) {

            if (request.applicationDate()
                    .isAfter(LocalDate.now())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Date invalide");
            }

            app.applicationDate = request.applicationDate();
        }

        return repository.save(app);
    }

    public void delete(Long id) {
        repository.delete(findApplication(id));
    }
}