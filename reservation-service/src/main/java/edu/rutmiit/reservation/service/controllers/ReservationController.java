package edu.rutmiit.reservation.service.controllers;

import edu.rutmiit.reservation.apicontract.dto.*;
import edu.rutmiit.reservation.apicontract.endpoints.ReservationApi;
import edu.rutmiit.reservation.service.assemblers.ReservationModelAssembler;
import edu.rutmiit.reservation.service.service.ReservationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер бронирований.
 */
@RestController
public class ReservationController implements ReservationApi {

    private final ReservationService reservationService;
    private final ReservationModelAssembler reservationModelAssembler;
    private final PagedResourcesAssembler<ReservationResponse> pagedResourcesAssembler;

    public ReservationController(ReservationService reservationService,
                                 ReservationModelAssembler reservationModelAssembler,
                                 PagedResourcesAssembler<ReservationResponse> pagedResourcesAssembler) {
        this.reservationService = reservationService;
        this.reservationModelAssembler = reservationModelAssembler;
        this.pagedResourcesAssembler = pagedResourcesAssembler;
    }

    @Override
    public PagedModel<EntityModel<ReservationResponse>> getAllReservations(ReservationStatus status, int page, int size) {
        PagedResponse<ReservationResponse> paged = reservationService.findAll(status, page, size);
        Page<ReservationResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedResourcesAssembler.toModel(springPage, reservationModelAssembler);
    }

    @Override
    public EntityModel<ReservationResponse> getReservationById(Long id) {
        return reservationModelAssembler.toModel(reservationService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<ReservationResponse>> createReservation(ReservationRequest request) {
        ReservationResponse created = reservationService.create(request);
        EntityModel<ReservationResponse> model = reservationModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<ReservationResponse> updateReservation(Long id, UpdateReservationRequest request) {
        return reservationModelAssembler.toModel(reservationService.update(id, request));
    }

    @Override
    public EntityModel<ReservationResponse> patchReservation(Long id, PatchReservationRequest request) {
        return reservationModelAssembler.toModel(reservationService.patch(id, request));
    }

    @Override
    public EntityModel<ReservationResponse> payReservation(Long id) {
        return reservationModelAssembler.toModel(reservationService.pay(id));
    }

    @Override
    public EntityModel<ReservationResponse> cancelReservation(Long id) {
        return reservationModelAssembler.toModel(reservationService.cancel(id));
    }
}
