package com.booking.user.grpc;

import com.booking.user.model.User;
import com.booking.user.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class UserGrpcServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    private final UserRepository userRepository;

    @Override
    public void validateUser(ValidateUserRequest request, StreamObserver<ValidateUserResponse> responseObserver) {
        log.info("gRPC ValidateUser called for userId: {}", request.getUserId());

        Optional<User> userOpt = userRepository.findByUserId(request.getUserId());

        ValidateUserResponse.Builder responseBuilder = ValidateUserResponse.newBuilder();

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            responseBuilder
                    .setValid(true)
                    .setEmail(user.getEmail())
                    .setFirstName(user.getFirstName())
                    .setLastName(user.getLastName());
            log.info("User validation successful: {}", request.getUserId());
        } else {
            responseBuilder.setValid(false);
            log.warn("User validation failed: {}", request.getUserId());
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getUserById(GetUserByIdRequest request, StreamObserver<GetUserByIdResponse> responseObserver) {
        log.info("gRPC GetUserById called for userId: {}", request.getUserId());

        Optional<User> userOpt = userRepository.findByUserId(request.getUserId());

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            GetUserByIdResponse response = GetUserByIdResponse.newBuilder()
                    .setUserId(user.getUserId())
                    .setEmail(user.getEmail())
                    .setFirstName(user.getFirstName())
                    .setLastName(user.getLastName())
                    .setPhoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber() : "")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("GetUserById successful: {}", request.getUserId());
        } else {
            log.error("User not found: {}", request.getUserId());
            responseObserver.onError(new RuntimeException("User not found: " + request.getUserId()));
        }
    }
}
