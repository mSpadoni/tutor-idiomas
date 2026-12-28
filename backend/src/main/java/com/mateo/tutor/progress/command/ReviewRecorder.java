package com.mateo.tutor.progress.command;

import com.mateo.tutor.cards.CardReviewed;
import com.mateo.tutor.progress.model.ReviewRecord;
import com.mateo.tutor.progress.model.ReviewRecordRepository;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** Escucha cada respuesta del usuario y la agrega al historial (RF-29). */
// @Component: Spring crea un objeto de esta clase al arrancar y lo conecta con los avisos.
@Component
class ReviewRecorder {

    private final ReviewRecordRepository reviewRecords;

    /** Recibe de Spring el repositorio del historial. */
    ReviewRecorder(ReviewRecordRepository reviewRecords) {
        this.reviewRecords = reviewRecords;
    }

    /** Convierte el aviso en una fila y la agrega. Si el mismo aviso llega otra vez, no se repite. */
    // @ApplicationModuleListener: Spring llama al método cuando se guardó la transacción que publicó el aviso.
    // Lo hace en otro hilo y con una transacción propia. Si falla, el aviso queda guardado para reintentarlo.
    @ApplicationModuleListener
    void recordReview(CardReviewed review) {
        reviewRecords.addIfAbsent(new ReviewRecord(
                review.reviewId(), review.cardId(), review.type(), review.reviewedAt(),
                review.levelBefore(), review.levelAfter(),
                review.intervalBefore(), review.intervalAfter(),
                review.easeBefore(), review.easeAfter()));
    }
}
