package com.example.githubaccessreport;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class GitHubService {

    private final WebClient webClient;

    public GitHubService(WebClient webClient) {
        this.webClient = webClient;
    }

    private <T> Mono<List<T>> getPagedList(String uri, Class<T> clazz) {
        return webClient.get()
                .uri(uri)
                .exchangeToFlux(response -> handleResponse(response, clazz))
                .collectList();
    }

    private <T> reactor.core.publisher.Flux<T> handleResponse(ClientResponse response, Class<T> clazz) {
        if (response.statusCode().is2xxSuccessful()) {
            return response.bodyToFlux(clazz);
        }

        return response.bodyToMono(String.class)
                .defaultIfEmpty("")
                .flatMapMany(body -> reactor.core.publisher.Flux.error(
                        new RuntimeException("GitHub API error: " + response.statusCode() + " " + body)));
    }

    public Mono<List<Repository>> getOrganizationRepos(String org) {
        // Note: For full scale, implement pagination using Link header
        return getPagedList("/orgs/" + org + "/repos?per_page=100", Repository.class);
    }

    public Mono<List<Collaborator>> getRepoCollaborators(String owner, String repo) {
        // Note: For full scale, implement pagination
        return getPagedList("/repos/" + owner + "/" + repo + "/collaborators?per_page=100", Collaborator.class);
    }
}
