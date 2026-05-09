import mongoose from 'mongoose';

const viagemSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  inicioViagem: { type: Date, required: true },
  fimViagem: { type: Date, default: null },
  clienteId: { type: Number, required: true },
  bicicletaId: { type: Number, required: true },
  estacaoOrigemId: { type: Number, required: true },
  estacaoDestinoId: { type: Number, default: null },
});

export const Viagem = mongoose.model('Viagem', viagemSchema);
