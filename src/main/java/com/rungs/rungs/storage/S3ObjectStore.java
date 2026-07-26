package com.rungs.rungs.storage;

import com.rungs.rungs.config.StorageProperties;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
public class S3ObjectStore implements ObjectStore {

	private static final Logger log = LoggerFactory.getLogger(S3ObjectStore.class);

	private final S3Client s3;
	private final S3Presigner presigner;
	private final StorageProperties properties;

	public S3ObjectStore(S3Client s3, S3Presigner presigner, StorageProperties properties) {
		this.s3 = s3;
		this.presigner = presigner;
		this.properties = properties;
	}

	@Override
	public String bucket() {
		return properties.bucket();
	}

	@Override
	public PresignedUpload presignPut(String key, String contentType) {
		PutObjectRequest put = PutObjectRequest.builder()
				.bucket(properties.bucket())
				.key(key)
				.contentType(contentType)
				.build();

		var presigned = presigner.presignPutObject(PutObjectPresignRequest.builder()
				.signatureDuration(properties.presignTtl())
				.putObjectRequest(put)
				.build());

		// The URL itself is a credential and is deliberately not logged.
		log.debug("Presigned PUT: bucket={} key={} contentType={} expires={}", properties.bucket(), key, contentType,
				presigned.expiration());
		return new PresignedUpload(presigned.url().toString(), presigned.expiration());
	}

	@Override
	public Optional<StoredObject> head(String key) {
		try {
			HeadObjectResponse response = s3.headObject(HeadObjectRequest.builder()
					.bucket(properties.bucket())
					.key(key)
					.build());
			log.debug("Head object: bucket={} key={} size={}", properties.bucket(), key, response.contentLength());
			return Optional.of(new StoredObject(response.contentLength(), response.eTag(), response.versionId()));
		}
		catch (NoSuchKeyException ex) {
			log.debug("Head object: bucket={} key={} not found", properties.bucket(), key);
			return Optional.empty();
		}
		catch (S3Exception ex) {
			// A HEAD on a missing key has no response body, so some S3 implementations
			// surface it as a bare 404 rather than NoSuchKey.
			if (ex.statusCode() == 404) {
				log.debug("Head object: bucket={} key={} not found", properties.bucket(), key);
				return Optional.empty();
			}
			throw ex;
		}
	}
}
