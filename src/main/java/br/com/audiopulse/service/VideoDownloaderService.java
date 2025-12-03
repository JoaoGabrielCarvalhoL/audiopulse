package br.com.audiopulse.service;

import br.com.audiopulse.payload.LinkRequest;

import java.nio.file.Path;

public interface VideoDownloaderService {

    Path download(final LinkRequest link);
}
