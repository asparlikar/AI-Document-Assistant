
package com.ai.doc.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SimilarityService {

	private static final Logger log = LoggerFactory.getLogger(SimilarityService.class);

	public double cosineSimilarity(double[] vectorA, double[] vectorB) {

		log.debug("Calculating cosine similarity. Vector dimensions: {} and {}", vectorA.length, vectorB.length);

		if (vectorA.length != vectorB.length) {
			log.error("Vector dimension mismatch. Vector A: {}, Vector B: {}", vectorA.length, vectorB.length);

			throw new IllegalArgumentException("Vectors must have the same dimensions");
		}

		double dotProduct = 0.0;
		double magnitudeA = 0.0;
		double magnitudeB = 0.0;

		for (int i = 0; i < vectorA.length; i++) {

			dotProduct += vectorA[i] * vectorB[i];

			magnitudeA += vectorA[i] * vectorA[i];

			magnitudeB += vectorB[i] * vectorB[i];
		}

		if (magnitudeA == 0 || magnitudeB == 0) {
			log.warn("Zero magnitude detected. Returning similarity 0");
			return 0.0;
		}

		double similarity = dotProduct / (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));

		log.debug("Cosine similarity calculated: {}", similarity);

		return similarity;
	}
}
