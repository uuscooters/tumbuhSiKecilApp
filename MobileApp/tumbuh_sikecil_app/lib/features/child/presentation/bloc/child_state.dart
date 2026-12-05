import 'package:equatable/equatable.dart';
import 'package:tumbuh_sikecil_app/features/child/domain/entities/child_entity.dart';

abstract class ChildState extends Equatable {
  const ChildState();

  @override
  List<Object?> get props => [];
}

class ChildInitial extends ChildState {}

class ChildLoading extends ChildState {}

class ChildLoaded extends ChildState {
  final List<ChildEntity> children;

  const ChildLoaded(this.children);

  @override
  List<Object?> get props => [children];
}

class ChildCreatedSuccess extends ChildState {
  final ChildEntity child;
  const ChildCreatedSuccess(this.child);

  @override
  List<Object?> get props => [child];
}

class ChildFailure extends ChildState {
  final String message;
  const ChildFailure(this.message);

  @override
  List<Object?> get props => [message];
}
