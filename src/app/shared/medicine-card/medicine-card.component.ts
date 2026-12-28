import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Medicine } from './medicine.model';

@Component({
  selector: 'app-medicine-card',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './medicine-card.component.html',
  styleUrl: './medicine-card.component.css'
})
export class MedicineCardComponent {
  @Input({ required: true }) medicine!: Medicine;
  @Output() addToCart = new EventEmitter<Medicine>();
}
