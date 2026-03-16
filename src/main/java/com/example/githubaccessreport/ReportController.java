package com.example.githubaccessreport;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final GitHubService gitHubService;

    public ReportController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/report/{org}")
    public Mono<Map<String, List<RepoAccess>>> getReport(@PathVariable String org) {
        return gitHubService.getOrganizationRepos(org)
                .flatMapMany(repos -> Flux.fromIterable(repos))
                .flatMap(repo -> {
                    String[] parts = repo.getFull_name().split("/");
                    String owner = parts[0];
                    String repoName = parts[1];
                    return gitHubService.getRepoCollaborators(owner, repoName)
                            .flatMapMany(collaborators -> Flux.fromIterable(collaborators))
                            .map(collaborator -> Tuples.of(collaborator.getLogin(),
                                    new RepoAccess(repo.getName(), collaborator.getPermissions())));
                }, 10) // Concurrency of 10 to handle multiple repos in parallel
                .collectMultimap(Tuple2::getT1, Tuple2::getT2)
                .map(multimap -> multimap.entrySet().stream()
                        .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().stream().collect(Collectors.toList()))));
    }
}