import 'package:equatable/equatable.dart';

abstract class ChildEvent extends Equatable {
  const ChildEvent();

  @override
  List<Object?> get props => [];
}

class FetchChildrenEvent extends ChildEvent {}

class CreateChildSubmittedEvent extends ChildEvent {
  final String name;
  final String gender;
  final DateTime dateOfBirth;
  final String? photoUrl;

  const CreateChildSubmittedEvent({
    required this.name,
    required this.gender,
    required this.dateOfBirth,
    this.photoUrl,
  });

  @override
  List<Object?> get props => [name, gender, dateOfBirth];
}
