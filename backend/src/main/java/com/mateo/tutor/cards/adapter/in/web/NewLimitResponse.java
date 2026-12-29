package com.mateo.tutor.cards.adapter.in.web;

/** El límite guardado, como lo recibe la pantalla. */
// record: clase para llevar datos que no cambian. Spring la convierte en JSON con ese mismo nombre.
record NewLimitResponse(int newCardsPerDay) {
}
