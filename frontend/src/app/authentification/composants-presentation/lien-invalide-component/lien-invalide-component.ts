import { Component, inject, OnInit, PLATFORM_ID } from '@angular/core';
import { FooterComponent } from '../../../footer-component/footer-component';
import { LucideAngularModule } from 'lucide-angular';
import { Router } from '@angular/router';
import { CommonModule, isPlatformBrowser } from '@angular/common';

@Component({
  selector: 'app-lien-invalide-component',
  imports: [FooterComponent, LucideAngularModule, CommonModule],
  templateUrl: './lien-invalide-component.html',
  styleUrl: './lien-invalide-component.css',
})
export class LienInvalideComponent {}
