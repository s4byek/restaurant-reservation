package edu.rutmiit.reservation.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.66.0)",
    comments = "Source: reservation_analytics.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ReservationAnalyticsGrpc {

  private ReservationAnalyticsGrpc() {}

  public static final java.lang.String SERVICE_NAME = "reservationanalytics.ReservationAnalytics";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<edu.rutmiit.reservation.grpc.AnalyzeReservationRequest,
      edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> getAnalyzeReservationMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AnalyzeReservation",
      requestType = edu.rutmiit.reservation.grpc.AnalyzeReservationRequest.class,
      responseType = edu.rutmiit.reservation.grpc.ReservationAnalysisResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<edu.rutmiit.reservation.grpc.AnalyzeReservationRequest,
      edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> getAnalyzeReservationMethod() {
    io.grpc.MethodDescriptor<edu.rutmiit.reservation.grpc.AnalyzeReservationRequest, edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> getAnalyzeReservationMethod;
    if ((getAnalyzeReservationMethod = ReservationAnalyticsGrpc.getAnalyzeReservationMethod) == null) {
      synchronized (ReservationAnalyticsGrpc.class) {
        if ((getAnalyzeReservationMethod = ReservationAnalyticsGrpc.getAnalyzeReservationMethod) == null) {
          ReservationAnalyticsGrpc.getAnalyzeReservationMethod = getAnalyzeReservationMethod =
              io.grpc.MethodDescriptor.<edu.rutmiit.reservation.grpc.AnalyzeReservationRequest, edu.rutmiit.reservation.grpc.ReservationAnalysisResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AnalyzeReservation"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.reservation.grpc.AnalyzeReservationRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  edu.rutmiit.reservation.grpc.ReservationAnalysisResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReservationAnalyticsMethodDescriptorSupplier("AnalyzeReservation"))
              .build();
        }
      }
    }
    return getAnalyzeReservationMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ReservationAnalyticsStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsStub>() {
        @java.lang.Override
        public ReservationAnalyticsStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReservationAnalyticsStub(channel, callOptions);
        }
      };
    return ReservationAnalyticsStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ReservationAnalyticsBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsBlockingStub>() {
        @java.lang.Override
        public ReservationAnalyticsBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReservationAnalyticsBlockingStub(channel, callOptions);
        }
      };
    return ReservationAnalyticsBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ReservationAnalyticsFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReservationAnalyticsFutureStub>() {
        @java.lang.Override
        public ReservationAnalyticsFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReservationAnalyticsFutureStub(channel, callOptions);
        }
      };
    return ReservationAnalyticsFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void analyzeReservation(edu.rutmiit.reservation.grpc.AnalyzeReservationRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAnalyzeReservationMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ReservationAnalytics.
   */
  public static abstract class ReservationAnalyticsImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ReservationAnalyticsGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ReservationAnalytics.
   */
  public static final class ReservationAnalyticsStub
      extends io.grpc.stub.AbstractAsyncStub<ReservationAnalyticsStub> {
    private ReservationAnalyticsStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReservationAnalyticsStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReservationAnalyticsStub(channel, callOptions);
    }

    /**
     */
    public void analyzeReservation(edu.rutmiit.reservation.grpc.AnalyzeReservationRequest request,
        io.grpc.stub.StreamObserver<edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAnalyzeReservationMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ReservationAnalytics.
   */
  public static final class ReservationAnalyticsBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ReservationAnalyticsBlockingStub> {
    private ReservationAnalyticsBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReservationAnalyticsBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReservationAnalyticsBlockingStub(channel, callOptions);
    }

    /**
     */
    public edu.rutmiit.reservation.grpc.ReservationAnalysisResponse analyzeReservation(edu.rutmiit.reservation.grpc.AnalyzeReservationRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAnalyzeReservationMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ReservationAnalytics.
   */
  public static final class ReservationAnalyticsFutureStub
      extends io.grpc.stub.AbstractFutureStub<ReservationAnalyticsFutureStub> {
    private ReservationAnalyticsFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReservationAnalyticsFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReservationAnalyticsFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<edu.rutmiit.reservation.grpc.ReservationAnalysisResponse> analyzeReservation(
        edu.rutmiit.reservation.grpc.AnalyzeReservationRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAnalyzeReservationMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_ANALYZE_RESERVATION = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_ANALYZE_RESERVATION:
          serviceImpl.analyzeReservation((edu.rutmiit.reservation.grpc.AnalyzeReservationRequest) request,
              (io.grpc.stub.StreamObserver<edu.rutmiit.reservation.grpc.ReservationAnalysisResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getAnalyzeReservationMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              edu.rutmiit.reservation.grpc.AnalyzeReservationRequest,
              edu.rutmiit.reservation.grpc.ReservationAnalysisResponse>(
                service, METHODID_ANALYZE_RESERVATION)))
        .build();
  }

  private static abstract class ReservationAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ReservationAnalyticsBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return edu.rutmiit.reservation.grpc.ReservationAnalyticsOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ReservationAnalytics");
    }
  }

  private static final class ReservationAnalyticsFileDescriptorSupplier
      extends ReservationAnalyticsBaseDescriptorSupplier {
    ReservationAnalyticsFileDescriptorSupplier() {}
  }

  private static final class ReservationAnalyticsMethodDescriptorSupplier
      extends ReservationAnalyticsBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ReservationAnalyticsMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (ReservationAnalyticsGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ReservationAnalyticsFileDescriptorSupplier())
              .addMethod(getAnalyzeReservationMethod())
              .build();
        }
      }
    }
    return result;
  }
}
