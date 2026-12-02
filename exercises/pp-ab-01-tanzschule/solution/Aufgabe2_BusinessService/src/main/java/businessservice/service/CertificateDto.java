package businessservice.service;

/** A dancer who earned the course certificate: lessons present and attendance rate in whole percent. */
public record CertificateDto(String dancer, int present, int percent) {
}
