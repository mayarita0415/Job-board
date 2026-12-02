package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.*;
import esprit.canditature.service.CandidatureService;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;
    private final CandidatureService service;

    public CandidatureRestApi(CandidatClient candidatClient,
                              JobClient jobClient,
                              CandidatureService service) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
        this.service = service;
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        return jobClient.findById(id);
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatureResponse create(
            @RequestBody CandidatureRequest request) {
        return service.create(request);
    }

    @GetMapping("/applications")
    public List<Application> findAll(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse findById(
            @PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/applications/{id}")
    public Application update(
            @PathVariable Long id,
            @RequestBody CandidatureRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}