package com.internshipportal.identity.cv;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class StudentCvService {
    private final StudentCvRepository repository;
    private final Path storageDirectory;
    private final long maxSize;
    public StudentCvService(StudentCvRepository repository,
            @Value("${portal.cv.storage-dir:./uploads/cvs}") String directory,
            @Value("${portal.cv.max-size-bytes:2097152}") long maxSize) {
        this.repository = repository; this.storageDirectory = Path.of(directory).toAbsolutePath().normalize(); this.maxSize = maxSize;
    }
    @Transactional
    public CvMetadata upload(long studentId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select a PDF CV to upload");
        if (file.getSize() > maxSize) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "CV must be 2 MB or smaller");
        String name = file.getOriginalFilename() == null ? "cv.pdf" : Path.of(file.getOriginalFilename()).getFileName().toString();
        if (!name.toLowerCase().endsWith(".pdf")) throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF files are accepted");
        try {
            byte[] bytes = file.getBytes();
            if (bytes.length < 5 || bytes[0] != '%' || bytes[1] != 'P' || bytes[2] != 'D' || bytes[3] != 'F' || bytes[4] != '-') {
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "The uploaded file is not a valid PDF document");
            }
            Files.createDirectories(storageDirectory);
            String stored = UUID.randomUUID() + ".pdf";
            Path destination = storageDirectory.resolve(stored).normalize();
            if (!destination.startsWith(storageDirectory)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
            Files.write(destination, bytes);
            StudentCv previous = repository.findById(studentId).orElse(null);
            StudentCv cv = new StudentCv(studentId, name, stored, bytes.length);
            if (previous != null) previous.getAuthorisedUserIds().forEach(cv::authorise);
            return CvMetadata.from(repository.save(cv));
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store the CV file", ex);
        }
    }
    @Transactional(readOnly = true)
    public StudentCv getMetadata(long studentId) {
        return repository.findById(studentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "This student has not uploaded a CV"));
    }
    @Transactional(readOnly = true)
    public Resource getFile(long studentId) {
        StudentCv cv = getMetadata(studentId);
        Path path = storageDirectory.resolve(cv.getStoredFileName()).normalize();
        if (!path.startsWith(storageDirectory) || !Files.exists(path)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CV file could not be found");
        return new FileSystemResource(path);
    }
    @Transactional
    public void authorise(long studentId, long userId) {
        if (studentId == userId) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You already have access to your own CV");
        StudentCv cv = getMetadata(studentId); cv.authorise(userId); repository.save(cv);
    }
    @Transactional
    public void revoke(long studentId, long userId) {
        StudentCv cv = getMetadata(studentId); cv.revoke(userId); repository.save(cv);
    }
    @Transactional(readOnly = true)
    public boolean isAuthorised(long studentId, long userId) { return getMetadata(studentId).canBeAccessedBy(userId); }
}
