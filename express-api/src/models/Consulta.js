import mongoose from 'mongoose';

const consultaSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  autor: { type: String, required: true },
  dataHora: { type: Date, required: true },
  localidadeId: { type: Number, required: true },
});

export const Consulta = mongoose.model('Consulta', consultaSchema);
