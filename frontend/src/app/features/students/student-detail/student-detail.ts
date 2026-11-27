import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { StudentService } from '../student.service';
import { Usuario } from '../student.model';

@Component({
  selector: 'app-student-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './student-detail.html',
  styleUrl: './student-detail.css'
})
export class StudentDetail implements OnInit {
  usuario = signal<Usuario | null>(null);

  constructor(private route: ActivatedRoute, private studentService: StudentService) {}

  ngOnInit(): void {
    const login = this.route.snapshot.paramMap.get('codigo');
    if (login) {
      this.studentService.obtener(login).subscribe((u) => this.usuario.set(u));
    }
  }
}
