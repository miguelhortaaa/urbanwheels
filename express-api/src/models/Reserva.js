import mongoose from 'mongoose';

const reservaSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  clienteId: { type: Number, required: true },
  bicicletaId: { type: Number, required: true },
  dataReserva: { type: Date, required: true },
});

export const Reserva = mongoose.model('Reserva', reservaSchema);
